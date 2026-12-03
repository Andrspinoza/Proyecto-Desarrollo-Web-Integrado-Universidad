package com.utp.quesale.iam.infrastructure.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.utp.quesale.iam.domain.aggregates.University;
import com.utp.quesale.iam.domain.repositories.UniversityRepository;
import com.utp.quesale.iam.domain.services.VerificationEmailSender;
import com.utp.quesale.iam.domain.valueobjects.EmailDomain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:terms;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long",
        "app.legal.terms-version=2026-12-02"
})
class TermsFlowIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired UniversityRepository universities;
    @Autowired AccountJpaRepository accounts;
    @MockitoBean VerificationEmailSender sender;

    @Test
    void registrationRecordsTheTermsAndOlderAccountsMustAcceptThem() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        Long universityId = universities.save(new University("Prueba terminos", new EmailDomain("terminos.edu"))).getId();

        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content(body(universityId, "no@terminos.edu", ",\"acceptedTerms\":false")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                .content(body(universityId, "sin@terminos.edu", "")))
                .andExpect(status().isBadRequest());

        Long accepted = register(mvc, universityId, "si@terminos.edu", ",\"acceptedTerms\":true");
        mvc.perform(get("/api/v1/legal/terms").header("X-Student-Id", accepted))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.acceptedVersion").value("2026-12-02"))
                .andExpect(jsonPath("$.mustAccept").value(false));

        Long older = register(mvc, universityId, "antiguo@terminos.edu", ",\"acceptedTerms\":true");
        AccountEntity account = accounts.findAll().stream().filter(a -> a.getStudentId().equals(older)).findFirst().orElseThrow();
        account.acceptTerms("2025-01-01", java.time.Instant.parse("2025-01-01T00:00:00Z"));
        accounts.save(account);
        mvc.perform(get("/api/v1/legal/terms").header("X-Student-Id", older))
                .andExpect(jsonPath("$.mustAccept").value(true));
        mvc.perform(post("/api/v1/legal/terms/accept").header("X-Student-Id", older)
                        .contentType("application/json").content("{\"version\":\"2025-01-01\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/legal/terms/accept").header("X-Student-Id", older)
                        .contentType("application/json").content("{\"version\":\"2026-12-02\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mustAccept").value(false));
    }

    private Long register(MockMvc mvc, Long universityId, String email, String extra) throws Exception {
        String response = mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content(body(universityId, email, extra)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(response).get("studentId").asLong();
    }

    private static String body(Long universityId, String email, String extra) {
        return "{\"universityId\":" + universityId + ",\"email\":\"" + email
                + "\",\"password\":\"Password123\",\"firstName\":\"Ana\",\"lastName\":\"Perez\",\"birthDate\":\"2004-05-10\"" + extra + "}";
    }
}
