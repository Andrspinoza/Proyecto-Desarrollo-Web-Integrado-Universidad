package com.utp.quesale.iam.application;

import com.utp.quesale.iam.application.commands.ConfirmEmailVerificationCommand;
import com.utp.quesale.iam.application.commands.IssueEmailVerificationCommand;
import com.utp.quesale.iam.application.commands.ResendEmailVerificationCommand;
import com.utp.quesale.iam.application.dtos.EmailVerificationStatusDto;
import com.utp.quesale.iam.application.handlers.commands.EmailVerificationCommandHandler;
import com.utp.quesale.iam.application.handlers.queries.GetEmailVerificationStatusQueryHandler;
import com.utp.quesale.iam.application.queries.GetEmailVerificationStatusQuery;
import com.utp.quesale.iam.domain.exceptions.EmailAlreadyVerifiedException;
import com.utp.quesale.iam.domain.exceptions.EmailVerificationNotFoundException;
import com.utp.quesale.iam.domain.exceptions.InvalidVerificationCodeException;
import com.utp.quesale.iam.domain.exceptions.ResendTooSoonException;
import com.utp.quesale.iam.domain.exceptions.TooManyVerificationAttemptsException;
import com.utp.quesale.iam.domain.exceptions.VerificationTokenExpiredException;
import com.utp.quesale.iam.domain.valueobjects.VerificationCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class EmailVerificationCommandHandlerTest {

    private static final Instant NOW = Instant.parse("2026-11-18T12:00:00Z");
    private static final String EMAIL = "camila@utp.edu.pe";

    private InMemoryEmailVerificationRepository repository;
    private RecordingVerificationEmailSender sender;
    private EmailVerificationCommandHandler handler;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmailVerificationRepository();
        sender = new RecordingVerificationEmailSender();
        handler = handlerAt(NOW);
    }

    private EmailVerificationCommandHandler handlerAt(Instant instant) {
        return new EmailVerificationCommandHandler(repository, sender, Clock.fixed(instant, ZoneOffset.UTC), 15, 60);
    }

    private void issueFor(Long studentId) {
        handler.handle(new IssueEmailVerificationCommand(studentId, "Camila@UTP.edu.pe", "Camila"));
    }

    private String wrongCode() {
        return sender.last().code().equals("000000") ? "111111" : "000000";
    }

    @Test
    @DisplayName("Emitir guarda el hash del código y envía el código de 6 dígitos sin enlaces")
    void issueStoresHashAndSendsCode() {
        issueFor(1L);

        RecordingVerificationEmailSender.Sent sent = sender.last();
        assertEquals(EMAIL, sent.toEmail());
        assertEquals("Camila", sent.recipientName());
        assertTrue(sent.code().matches("\\d{6}"));
        assertTrue(repository.findByTokenHash(VerificationCode.hashOf(EMAIL, sent.code())).isPresent());
        assertEquals(NOW.plusSeconds(15 * 60), repository.findLatestByStudentId(1L).orElseThrow().getExpiresAt());
    }

    @Test
    @DisplayName("Confirmar con el correo y el código correctos deja el correo verificado")
    void confirmMarksAsVerified() {
        issueFor(1L);

        EmailVerificationStatusDto status = handler.handle(new ConfirmEmailVerificationCommand("Camila@UTP.edu.pe", sender.last().code()));

        assertTrue(status.verified());
        assertEquals(1L, status.studentId());
        assertEquals(NOW, status.verifiedAt());
        assertTrue(repository.findVerifiedByStudentId(1L).isPresent());
    }

    @Test
    @DisplayName("Confirmar dos veces con el mismo código no falla")
    void confirmIsIdempotent() {
        issueFor(1L);
        String code = sender.last().code();

        handler.handle(new ConfirmEmailVerificationCommand(EMAIL, code));
        EmailVerificationStatusDto again = handler.handle(new ConfirmEmailVerificationCommand(EMAIL, code));

        assertTrue(again.verified());
    }

    @Test
    @DisplayName("Un código incorrecto se rechaza y el intento queda guardado")
    void wrongCodeIsRejectedAndCounted() {
        issueFor(1L);

        assertThrows(InvalidVerificationCodeException.class,
                () -> handler.handle(new ConfirmEmailVerificationCommand(EMAIL, wrongCode())));

        assertEquals(1, repository.findLatestByStudentId(1L).orElseThrow().getFailedAttempts());
        assertTrue(repository.findVerifiedByStudentId(1L).isEmpty());
    }

    @Test
    @DisplayName("Después de 5 códigos incorrectos hay que pedir uno nuevo")
    void fiveWrongCodesLockIt() {
        issueFor(1L);
        String code = sender.last().code();
        for (int i = 0; i < 5; i++)
            assertThrows(InvalidVerificationCodeException.class,
                    () -> handler.handle(new ConfirmEmailVerificationCommand(EMAIL, wrongCode())));

        assertThrows(TooManyVerificationAttemptsException.class,
                () -> handler.handle(new ConfirmEmailVerificationCommand(EMAIL, code)));

        handlerAt(NOW.plusSeconds(61)).handle(new ResendEmailVerificationCommand(1L));
        assertTrue(handlerAt(NOW.plusSeconds(62))
                .handle(new ConfirmEmailVerificationCommand(EMAIL, sender.last().code())).verified());
    }

    @Test
    @DisplayName("Un correo sin código emitido se rechaza igual que un código incorrecto")
    void unknownEmailIsRejected() {
        assertThrows(InvalidVerificationCodeException.class,
                () -> handler.handle(new ConfirmEmailVerificationCommand("nadie@utp.edu.pe", "123456")));
    }

    @Test
    @DisplayName("Un código que no tiene 6 dígitos es una petición inválida")
    void malformedCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> handler.handle(new ConfirmEmailVerificationCommand(EMAIL, "12a")));
    }

    @Test
    @DisplayName("Un código vencido a los 15 minutos no confirma")
    void expiredCodeIsRejected() {
        issueFor(1L);
        String code = sender.last().code();

        assertThrows(VerificationTokenExpiredException.class,
                () -> handlerAt(NOW.plusSeconds(15 * 60)).handle(new ConfirmEmailVerificationCommand(EMAIL, code)));
        assertTrue(repository.findVerifiedByStudentId(1L).isEmpty());
    }

    @Test
    @DisplayName("Solo vale el último código emitido")
    void onlyTheLatestCodeWorks() {
        issueFor(1L);
        String first = sender.last().code();
        handlerAt(NOW.plusSeconds(61)).handle(new ResendEmailVerificationCommand(1L));
        String second = sender.last().code();

        if (!first.equals(second))
            assertThrows(InvalidVerificationCodeException.class,
                    () -> handlerAt(NOW.plusSeconds(62)).handle(new ConfirmEmailVerificationCommand(EMAIL, first)));
        assertTrue(handlerAt(NOW.plusSeconds(63)).handle(new ConfirmEmailVerificationCommand(EMAIL, second)).verified());
    }

    @Test
    @DisplayName("Reenviar antes del tiempo de espera se rechaza")
    void resendBeforeCooldownIsRejected() {
        issueFor(1L);

        assertThrows(ResendTooSoonException.class,
                () -> handlerAt(NOW.plusSeconds(10)).handle(new ResendEmailVerificationCommand(1L)));
        assertEquals(1, sender.sent().size());
    }

    @Test
    @DisplayName("Reenviar después del tiempo de espera emite otro código")
    void resendAfterCooldownIssuesNewCode() {
        issueFor(1L);

        handlerAt(NOW.plusSeconds(61)).handle(new ResendEmailVerificationCommand(1L));

        assertEquals(2, sender.sent().size());
        assertEquals(EMAIL, sender.last().toEmail());
        assertEquals("camila", sender.last().recipientName());
        assertEquals(2, repository.size());
    }

    @Test
    @DisplayName("Reenviar a un correo ya verificado se rechaza")
    void resendWhenAlreadyVerifiedIsRejected() {
        issueFor(1L);
        handler.handle(new ConfirmEmailVerificationCommand(EMAIL, sender.last().code()));

        assertThrows(EmailAlreadyVerifiedException.class,
                () -> handlerAt(NOW.plusSeconds(120)).handle(new ResendEmailVerificationCommand(1L)));
    }

    @Test
    @DisplayName("Reenviar sin una verificación previa no se encuentra")
    void resendWithoutPreviousVerificationIsRejected() {
        assertThrows(EmailVerificationNotFoundException.class,
                () -> handler.handle(new ResendEmailVerificationCommand(99L)));
    }

    @Test
    @DisplayName("La consulta de estado distingue verificado de pendiente")
    void statusQueryReflectsVerification() {
        GetEmailVerificationStatusQueryHandler query = new GetEmailVerificationStatusQueryHandler(repository);
        issueFor(1L);

        assertFalse(query.handle(new GetEmailVerificationStatusQuery(1L)).verified());

        handler.handle(new ConfirmEmailVerificationCommand(EMAIL, sender.last().code()));

        EmailVerificationStatusDto status = query.handle(new GetEmailVerificationStatusQuery(1L));
        assertTrue(status.verified());
        assertEquals(NOW, status.verifiedAt());
        assertFalse(query.handle(new GetEmailVerificationStatusQuery(2L)).verified());
    }
}
