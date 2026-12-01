package com.utp.quesale.subscriptions.interfaces;

import com.utp.quesale.iam.domain.aggregates.University;
import com.utp.quesale.iam.domain.repositories.UniversityRepository;
import com.utp.quesale.iam.domain.valueobjects.EmailDomain;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:subscriptions;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.enabled=false"
})
class SubscriptionsEndpointsIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired UniversityRepository universities;

    @Test void planesSuscripcionYCancelacion() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context).build();
        var university = universities.save(new University("Planes U", new EmailDomain("planes.edu")));
        mvc.perform(post("/api/v1/students").contentType("application/json").content(
                "{\"universityId\":" + university.getId() + ",\"email\":\"ana@planes.edu\",\"firstName\":\"Ana\",\"lastName\":\"Quispe\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/v1/plans").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[1].plan").value("CAMPUS"))
                .andExpect(jsonPath("$[1].monthlyPrice").value(4.90))
                .andExpect(jsonPath("$[1].available").value(true))
                .andExpect(jsonPath("$[2].available").value(false))
                .andExpect(jsonPath("$[0].seesWhoLikesYou").value(false));

        mvc.perform(get("/api/v1/subscriptions/me").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan.plan").value("FREE"));

        mvc.perform(post("/api/v1/subscriptions").header("X-Student-Id", 1).contentType("application/json")
                        .content("{\"plan\":\"FREE\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/subscriptions").header("X-Student-Id", 1).contentType("application/json")
                        .content("{\"plan\":\"CAMPUS\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plan.seesWhoLikesYou").value(true))
                .andExpect(jsonPath("$.endsAt").isNotEmpty());
        mvc.perform(post("/api/v1/subscriptions").header("X-Student-Id", 1).contentType("application/json")
                        .content("{\"plan\":\"CAMPUS_PRO\"}"))
                .andExpect(status().isConflict());

        mvc.perform(patch("/api/v1/subscriptions/me/cancel").header("X-Student-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan.plan").value("FREE"));
        mvc.perform(get("/api/v1/subscriptions/me").header("X-Student-Id", 1))
                .andExpect(jsonPath("$.plan.plan").value("FREE"));
    }
}
