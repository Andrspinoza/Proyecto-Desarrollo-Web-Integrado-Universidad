package com.utp.quesale.presence.interfaces;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.iam.infrastructure.security.JwtHttpFilter;
import com.utp.quesale.iam.infrastructure.security.JwtService;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import java.time.Instant;
import java.util.UUID;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:presenceflow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop", "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long"
})
@Transactional
class PresenceIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired EntityManager entityManager;
    @MockitoBean ConnectionsContextFacade connections;
    @MockitoBean ModerationContextFacade moderation;

    @Test
    void authenticatedPingIsVisibleOnlyToAnUnblockedConnection() throws Exception {
        Instant now = Instant.now();
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Presencia U"); university.setEmailDomain("presence.example"); university.setActive(true); university.setCreatedAt(now);
        entityManager.persist(university);
        StudentJpaEntity first = student(university, "first@presence.example", now);
        StudentJpaEntity second = student(university, "second@presence.example", now);
        StudentJpaEntity blocked = student(university, "blocked@presence.example", now);
        entityManager.flush();
        when(connections.areConnected(first.getId(), second.getId())).thenReturn(true);
        when(connections.areConnected(first.getId(), blocked.getId())).thenReturn(true);
        when(moderation.isBlocked(first.getId(), blocked.getId())).thenReturn(true);
        var jwt = new JwtService("a-secret-with-at-least-32-bytes-long");
        var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(new JwtHttpFilter(jwt, true)).build();
        mvc.perform(post("/api/v1/presence/ping").header("Authorization", "Bearer " + jwt.issue(second.getId())))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/presence").param("ids", second.getId() + "," + blocked.getId())
                        .header("Authorization", "Bearer " + jwt.issue(first.getId())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentId").value(second.getId())).andExpect(jsonPath("$[0].online").value(true));
        mvc.perform(get("/api/v1/presence").param("ids", second.getId().toString())).andExpect(status().isUnauthorized());
    }

    private StudentJpaEntity student(UniversityJpaEntity university, String email, Instant now) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(UUID.randomUUID().toString()); student.setUniversity(university); student.setEmail(email);
        student.setFirstName("Ana"); student.setLastName("Perez"); student.setCreatedAt(now);
        entityManager.persist(student);
        return student;
    }
}
