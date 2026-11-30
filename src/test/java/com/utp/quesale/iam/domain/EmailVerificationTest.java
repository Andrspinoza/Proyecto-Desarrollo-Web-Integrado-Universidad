package com.utp.quesale.iam.domain;

import com.utp.quesale.iam.domain.aggregates.EmailVerification;
import com.utp.quesale.iam.domain.exceptions.InvalidVerificationCodeException;
import com.utp.quesale.iam.domain.exceptions.TooManyVerificationAttemptsException;
import com.utp.quesale.iam.domain.exceptions.VerificationTokenExpiredException;
import com.utp.quesale.iam.domain.valueobjects.VerificationCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class EmailVerificationTest {

    private static final Instant NOW = Instant.parse("2026-11-18T12:00:00Z");

    private EmailVerification issue() {
        return EmailVerification.issue(5L, " Camila@UTP.edu.pe ", "hash", Duration.ofHours(24), NOW);
    }

    @Test
    @DisplayName("Al emitir queda pendiente, con el correo normalizado y vencimiento a 24 horas")
    void issuedVerificationIsPending() {
        EmailVerification verification = issue();

        assertFalse(verification.isVerified());
        assertNull(verification.getVerifiedAt());
        assertEquals("camila@utp.edu.pe", verification.getEmail());
        assertEquals(NOW.plus(Duration.ofHours(24)), verification.getExpiresAt());
        assertEquals(NOW, verification.getCreatedAt());
    }

    @Test
    @DisplayName("Confirmar antes de vencer la deja verificada")
    void confirmBeforeExpiry() {
        EmailVerification verification = issue();

        verification.confirm("hash", NOW.plusSeconds(60));

        assertTrue(verification.isVerified());
        assertEquals(NOW.plusSeconds(60), verification.getVerifiedAt());
    }

    @Test
    @DisplayName("Confirmar justo al vencer ya no se permite")
    void confirmAtExpiryIsRejected() {
        EmailVerification verification = issue();

        assertThrows(VerificationTokenExpiredException.class,
                () -> verification.confirm("hash", NOW.plus(Duration.ofHours(24))));
        assertFalse(verification.isVerified());
        assertTrue(verification.isExpired(NOW.plus(Duration.ofHours(24))));
        assertFalse(verification.isExpired(NOW.plusSeconds(1)));
    }

    @Test
    @DisplayName("Confirmar de nuevo conserva la fecha original")
    void confirmTwiceKeepsFirstDate() {
        EmailVerification verification = issue();
        verification.confirm("hash", NOW.plusSeconds(10));

        verification.confirm("hash", NOW.plus(Duration.ofDays(3)));

        assertEquals(NOW.plusSeconds(10), verification.getVerifiedAt());
    }

    @Test
    @DisplayName("Los datos obligatorios se validan")
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(null, "a@utp.edu.pe", "hash", Duration.ofHours(1), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(0L, "a@utp.edu.pe", "hash", Duration.ofHours(1), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(1L, "sin-arroba", "hash", Duration.ofHours(1), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(1L, " ", "hash", Duration.ofHours(1), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(1L, "a@utp.edu.pe", " ", Duration.ofHours(1), NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(1L, "a@utp.edu.pe", "hash", Duration.ZERO, NOW));
        assertThrows(IllegalArgumentException.class,
                () -> EmailVerification.issue(1L, "a@utp.edu.pe", "hash", Duration.ofHours(1), null));
    }

    @Test
    @DisplayName("Un código incorrecto suma un intento y no verifica")
    void wrongCodeCountsAnAttempt() {
        EmailVerification verification = issue();

        InvalidVerificationCodeException ex = assertThrows(InvalidVerificationCodeException.class,
                () -> verification.confirm("otro", NOW.plusSeconds(5)));

        assertFalse(verification.isVerified());
        assertEquals(1, verification.getFailedAttempts());
        assertTrue(ex.getMessage().contains("4"));
    }

    @Test
    @DisplayName("Tras 5 intentos fallidos ni el código correcto sirve")
    void fiveFailuresLockTheCode() {
        EmailVerification verification = issue();
        for (int i = 0; i < EmailVerification.MAX_ATTEMPTS; i++)
            assertThrows(InvalidVerificationCodeException.class, () -> verification.confirm("otro", NOW.plusSeconds(5)));

        assertTrue(verification.isLocked());
        assertThrows(TooManyVerificationAttemptsException.class, () -> verification.confirm("hash", NOW.plusSeconds(6)));
        assertFalse(verification.isVerified());
    }

    @Test
    @DisplayName("El código tiene 6 dígitos y su hash depende del correo")
    void codeHasSixDigitsAndHashDependsOnEmail() {
        VerificationCode code = VerificationCode.generate("camila@utp.edu.pe");

        assertTrue(code.raw().matches("[0-9]{6}"));
        assertEquals(64, code.hash().length());
        assertEquals(code.hash(), VerificationCode.hashOf(" Camila@UTP.edu.pe ", " " + code.raw() + " "));
        assertNotEquals(code.hash(), VerificationCode.hashOf("otra@utp.edu.pe", code.raw()));
        assertThrows(IllegalArgumentException.class, () -> VerificationCode.hashOf("camila@utp.edu.pe", "12345"));
        assertThrows(IllegalArgumentException.class, () -> VerificationCode.hashOf("camila@utp.edu.pe", "abcdef"));
        assertThrows(IllegalArgumentException.class, () -> VerificationCode.hashOf(" ", "123456"));
    }
}
