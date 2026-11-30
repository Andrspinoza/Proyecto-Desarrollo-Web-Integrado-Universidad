package com.utp.quesale.iam.interfaces;

import com.utp.quesale.iam.application.InMemoryEmailVerificationRepository;
import com.utp.quesale.iam.application.RecordingVerificationEmailSender;
import com.utp.quesale.iam.application.commands.IssueEmailVerificationCommand;
import com.utp.quesale.iam.application.handlers.commands.EmailVerificationCommandHandler;
import com.utp.quesale.iam.application.handlers.queries.GetEmailVerificationStatusQueryHandler;
import com.utp.quesale.iam.interfaces.controllers.EmailVerificationsController;
import com.utp.quesale.shared.interfaces.rest.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EmailVerificationsControllerTest {

    private static final Instant NOW = Instant.parse("2026-11-18T12:00:00Z");

    private MockMvc mockMvc;
    private EmailVerificationCommandHandler commandHandler;
    private RecordingVerificationEmailSender sender;

    @BeforeEach
    void setUp() {
        InMemoryEmailVerificationRepository repository = new InMemoryEmailVerificationRepository();
        sender = new RecordingVerificationEmailSender();
        commandHandler = new EmailVerificationCommandHandler(repository, sender,
                Clock.fixed(NOW, ZoneOffset.UTC), 15, 0);
        EmailVerificationsController controller = new EmailVerificationsController(commandHandler,
                new GetEmailVerificationStatusQueryHandler(repository));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private String issueCode(Long studentId) {
        commandHandler.handle(new IssueEmailVerificationCommand(studentId, "camila@utp.edu.pe", "Camila"));
        return sender.last().code();
    }

    private static String body(String code) {
        return "{\"email\":\"camila@utp.edu.pe\",\"code\":\"" + code + "\"}";
    }

    @Test
    @DisplayName("POST /confirm con el correo y el código deja al estudiante verificado")
    void confirmWithValidCode() throws Exception {
        String code = issueCode(3L);

        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json").content(body(code)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(3))
                .andExpect(jsonPath("$.verified").value(true));
    }

    @Test
    @DisplayName("POST /confirm con un código incorrecto responde 409")
    void confirmWithWrongCode() throws Exception {
        String code = issueCode(3L);

        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json")
                        .content(body(code.equals("000000") ? "111111" : "000000")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /confirm con un código que no tiene 6 dígitos responde 400")
    void confirmWithMalformedCode() throws Exception {
        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json").content(body("12ab")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /confirm sin datos responde 400")
    void confirmWithoutBody() throws Exception {
        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Un GET a /confirm no verifica la cuenta")
    void getDoesNotConfirm() throws Exception {
        String code = issueCode(3L);

        mockMvc.perform(get("/api/v1/email-verifications/confirm").param("code", code))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(get("/api/v1/email-verifications/status").header("X-Student-Id", 3))
                .andExpect(jsonPath("$.verified").value(false));
    }

    @Test
    @DisplayName("GET /status refleja pendiente y luego verificado")
    void statusBeforeAndAfter() throws Exception {
        String code = issueCode(3L);

        mockMvc.perform(get("/api/v1/email-verifications/status").header("X-Student-Id", 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verified").value(false));

        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json").content(body(code)));

        mockMvc.perform(get("/api/v1/email-verifications/status").header("X-Student-Id", 3))
                .andExpect(jsonPath("$.verified").value(true));
    }

    @Test
    @DisplayName("GET /status sin el header de estudiante responde 400")
    void statusWithoutHeader() throws Exception {
        mockMvc.perform(get("/api/v1/email-verifications/status"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /resend responde 202 y envía otro correo")
    void resendAccepted() throws Exception {
        issueCode(3L);

        mockMvc.perform(post("/api/v1/email-verifications/resend").header("X-Student-Id", 3))
                .andExpect(status().isAccepted());

        org.junit.jupiter.api.Assertions.assertEquals(2, sender.sent().size());
    }

    @Test
    @DisplayName("POST /resend de un correo ya verificado responde 409")
    void resendWhenVerified() throws Exception {
        String code = issueCode(3L);
        mockMvc.perform(post("/api/v1/email-verifications/confirm").contentType("application/json").content(body(code)));

        mockMvc.perform(post("/api/v1/email-verifications/resend").header("X-Student-Id", 3))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST /resend de un estudiante sin verificación previa responde 404")
    void resendWithoutPrevious() throws Exception {
        mockMvc.perform(post("/api/v1/email-verifications/resend").header("X-Student-Id", 99))
                .andExpect(status().isNotFound());
    }
}
