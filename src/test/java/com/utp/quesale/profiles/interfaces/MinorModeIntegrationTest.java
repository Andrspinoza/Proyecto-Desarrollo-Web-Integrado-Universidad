package com.utp.quesale.profiles.interfaces;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.utp.quesale.iam.domain.aggregates.University;
import com.utp.quesale.iam.domain.repositories.UniversityRepository;
import com.utp.quesale.iam.domain.services.VerificationEmailSender;
import com.utp.quesale.iam.domain.valueobjects.EmailDomain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:minormode;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long"
})
class MinorModeIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired UniversityRepository universities;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean VerificationEmailSender sender;

    @Test
    void minorsAndAdultsAreKeptApart() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        Long universityId = universities.save(new University("Prueba menores", new EmailDomain("menores.edu"))).getId();
        LocalDate today = LocalDate.now(ZoneId.of("America/Lima"));

        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content(body(universityId, "nino@menores.edu", "Nino", today.minusYears(15))))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content("{\"universityId\":" + universityId + ",\"email\":\"sinfecha@menores.edu\",\"password\":\"Password123\",\"firstName\":\"Sin\",\"lastName\":\"Fecha\"}"))
                .andExpect(status().isBadRequest());

        Long menor = register(mvc, universityId, "menor@menores.edu", "Menor", today.minusYears(17));
        Long adulto = register(mvc, universityId, "adulto@menores.edu", "Adulto", today.minusYears(20));
        Long otroMenor = register(mvc, universityId, "otro@menores.edu", "Otro", today.minusYears(16));
        jdbc.update("insert into email_verifications (student_id, email, token_hash, expires_at, verified_at, created_at, failed_attempts) "
                + "select id, email, concat('h', id), current_timestamp, current_timestamp, current_timestamp, 0 from students where email like '%@menores.edu'");

        mvc.perform(get("/api/v1/students/me/age").header("X-Student-Id", menor))
                .andExpect(jsonPath("$.minor").value(true)).andExpect(jsonPath("$.missing").value(false));
        mvc.perform(get("/api/v1/students/me/age").header("X-Student-Id", adulto))
                .andExpect(jsonPath("$.minor").value(false));
        mvc.perform(put("/api/v1/students/me/birth-date").header("X-Student-Id", menor).contentType("application/json")
                        .content("{\"birthDate\":\"" + today.minusYears(25) + "\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/v1/connections").header("X-Student-Id", adulto).contentType("application/json")
                        .content("{\"recipientId\":" + menor + "}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/connections").header("X-Student-Id", otroMenor).contentType("application/json")
                        .content("{\"recipientId\":" + menor + "}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/v1/students/discover").param("q", "").header("X-Student-Id", adulto))
                .andExpect(jsonPath("$[?(@.id == " + menor + ")]").doesNotExist());
        mvc.perform(get("/api/v1/students/" + menor).header("X-Student-Id", adulto)).andExpect(status().isNotFound());
    }

    private Long register(MockMvc mvc, Long universityId, String email, String name, LocalDate birthDate) throws Exception {
        String response = mvc.perform(post("/api/v1/auth/register").contentType("application/json")
                        .content(body(universityId, email, name, birthDate)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new ObjectMapper().readTree(response).get("studentId").asLong();
    }

    private static String body(Long universityId, String email, String name, LocalDate birthDate) {
        return "{\"universityId\":" + universityId + ",\"email\":\"" + email + "\",\"password\":\"Password123\",\"firstName\":\""
                + name + "\",\"lastName\":\"Prueba\",\"birthDate\":\"" + birthDate + "\",\"acceptedTerms\":true}";
    }
}
