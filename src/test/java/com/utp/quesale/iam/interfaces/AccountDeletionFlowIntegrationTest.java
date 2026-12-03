package com.utp.quesale.iam.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.utp.quesale.iam.domain.aggregates.University;
import com.utp.quesale.iam.domain.repositories.UniversityRepository;
import com.utp.quesale.iam.domain.services.AccountDeletionEmailSender;
import com.utp.quesale.iam.domain.services.VerificationEmailSender;
import com.utp.quesale.iam.domain.valueobjects.EmailDomain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:accountdeletion;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long",
        "app.features.account-deletion=true"
})
class AccountDeletionFlowIntegrationTest {
    private static final String PASSWORD = "Password123";

    @Autowired WebApplicationContext context;
    @Autowired UniversityRepository universities;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean VerificationEmailSender verificationSender;
    @MockitoBean AccountDeletionEmailSender deletionSender;

    private final ObjectMapper json = new ObjectMapper();
    private MockMvc mvc;
    private Long universityId;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        universityId = universities.findAll().stream().filter(u -> u.getName().equals("Prueba borrado")).findFirst()
                .orElseGet(() -> universities.save(new University("Prueba borrado", new EmailDomain("borrado.edu")))).getId();
    }

    @Test
    void immediateDeletionErasesTheDataAndFreesTheEmail() throws Exception {
        Long ana = register("ana@borrado.edu", "Ana");
        Long beto = register("beto@borrado.edu", "Beto");
        Long connection = json.readTree(mvc.perform(post("/api/v1/connections").header("X-Student-Id", ana)
                        .contentType("application/json").content("{\"recipientId\":" + beto + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(patch("/api/v1/connections/" + connection + "/accept").header("X-Student-Id", beto))
                .andExpect(status().isOk());
        sendMessage(ana, beto, "hola");
        sendMessage(beto, ana, "que tal");

        mvc.perform(post("/api/v1/account/deletion").header("X-Student-Id", ana)
                        .contentType("application/json").content("{\"password\":\"incorrecta\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/v1/account/deletion").header("X-Student-Id", ana)
                        .contentType("application/json").content("{\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.pending").value(true));
        mvc.perform(get("/api/v1/students/" + ana).header("X-Student-Id", beto)).andExpect(status().isNotFound());

        mvc.perform(post("/api/v1/account/deletion/code").header("X-Student-Id", ana)).andExpect(status().isAccepted());
        var code = ArgumentCaptor.forClass(String.class);
        verify(deletionSender).sendCode(eq("ana@borrado.edu"), code.capture());
        mvc.perform(post("/api/v1/account/deletion/confirm").header("X-Student-Id", ana).contentType("application/json")
                        .content("{\"code\":\"" + code.getValue() + "\",\"confirmationWord\":\"borrar\"}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/account/deletion/confirm").header("X-Student-Id", ana).contentType("application/json")
                        .content("{\"code\":\"" + code.getValue() + "\",\"confirmationWord\":\"ELIMINAR\"}"))
                .andExpect(status().isNoContent());

        assertEquals(0, count("select count(*) from messages where sender_id = ? or recipient_id = ?", ana, ana));
        assertEquals(0, count("select count(*) from connections where requester_id = ? or recipient_id = ?", ana, ana));
        assertEquals(0, count("select count(*) from auth_accounts where student_id = ?", ana));
        assertEquals(0, count("select count(*) from email_verifications where student_id = ?", ana));
        assertEquals("Usuario", jdbc.queryForObject("select first_name from students where id = ?", String.class, ana));
        assertEquals(1, count("select count(*) from auth_accounts where student_id = ?", beto));

        mvc.perform(post("/api/v1/auth/login").contentType("application/json")
                        .content("{\"email\":\"ana@borrado.edu\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isUnauthorized());
        assertNotEquals(ana, register("ana@borrado.edu", "Ana"));
    }

    @Test
    void cancellingKeepsTheAccount() throws Exception {
        Long carla = register("carla@borrado.edu", "Carla");
        mvc.perform(post("/api/v1/account/deletion").header("X-Student-Id", carla)
                        .contentType("application/json").content("{\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isAccepted());
        verify(deletionSender).sendScheduled(eq("carla@borrado.edu"), org.mockito.ArgumentMatchers.any());
        mvc.perform(delete("/api/v1/account/deletion").header("X-Student-Id", carla)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/account/deletion").header("X-Student-Id", carla))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pending").value(false));
        assertEquals(1, count("select count(*) from auth_accounts where student_id = ?", carla));
    }

    private Long register(String email, String name) throws Exception {
        String body = "{\"universityId\":" + universityId + ",\"email\":\"" + email + "\",\"password\":\"" + PASSWORD
                + "\",\"firstName\":\"" + name + "\",\"lastName\":\"Prueba\",\"birthDate\":\"2004-05-10\",\"acceptedTerms\":true}";
        JsonNode response = json.readTree(mvc.perform(post("/api/v1/auth/register").contentType("application/json").content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        return response.get("studentId").asLong();
    }

    private void sendMessage(Long from, Long to, String content) throws Exception {
        mvc.perform(post("/api/v1/messages").header("X-Student-Id", from).contentType("application/json")
                        .content("{\"recipientId\":" + to + ",\"content\":\"" + content + "\"}"))
                .andExpect(status().isCreated());
    }

    private int count(String sql, Object... args) {
        Integer value = jdbc.queryForObject(sql, Integer.class, args);
        return value == null ? 0 : value;
    }
}
