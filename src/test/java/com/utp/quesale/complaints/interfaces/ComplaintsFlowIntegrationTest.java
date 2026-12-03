package com.utp.quesale.complaints.interfaces;

import com.utp.quesale.complaints.domain.services.ComplaintNotifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:complaints;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long"
})
class ComplaintsFlowIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    com.utp.quesale.iam.infrastructure.security.JwtService jwt;
    @MockitoBean
    ComplaintNotifier notifier;

    @Test
    @DisplayName("Cualquiera puede registrar una hoja sin sesión; datos incompletos responden 400")
    void filesWithoutSession() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(new com.utp.quesale.iam.infrastructure.security.JwtHttpFilter(jwt, true)).build();
        String body = """
                {"fullName":"Ana Pérez","documentType":"DNI","documentNumber":"12345678","address":"Av. Lima 123",
                 "phone":"987654321","email":"ana@correo.pe","item":"SERVICE","amountCents":490,
                 "itemDescription":"Plan Campus","kind":"CLAIM","detail":"No se activó mi plan pagado.","request":"Activarlo."}
                """;
        mvc.perform(post("/api/v1/complaints").contentType("application/json").content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.startsWith("LR-")))
                .andExpect(jsonPath("$.responseBusinessDays").value(15));
        verify(notifier).sendCopies(any());
        mvc.perform(post("/api/v1/complaints").contentType("application/json").content("{\"fullName\":\"Ana\"}"))
                .andExpect(status().isBadRequest());
    }
}
