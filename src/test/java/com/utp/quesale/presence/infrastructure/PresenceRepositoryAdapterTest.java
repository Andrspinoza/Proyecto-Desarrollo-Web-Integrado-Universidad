package com.utp.quesale.presence.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.presence.infrastructure.persistence.PresenceRepositoryAdapter;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(PresenceRepositoryAdapter.class)
class PresenceRepositoryAdapterTest {
    @Autowired EntityManager entityManager;
    @Autowired PresenceRepositoryAdapter repository;

    @Test
    void storesPresenceAndLimitsWritesToOncePerMinute() {
        Instant now = Instant.parse("2026-12-03T12:00:00Z");
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Presencia U"); university.setEmailDomain("presence.example"); university.setActive(true); university.setCreatedAt(now);
        entityManager.persist(university);
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(UUID.randomUUID().toString()); student.setUniversity(university); student.setEmail("test@presence.example");
        student.setFirstName("Ana"); student.setLastName("Perez"); student.setCreatedAt(now);
        entityManager.persist(student); entityManager.flush();
        repository.ping(student.getId(), now);
        entityManager.flush(); entityManager.clear();
        repository.ping(student.getId(), now.plusSeconds(30));
        entityManager.flush(); entityManager.clear();
        assertEquals(now, repository.findByStudentIds(List.of(student.getId())).getFirst().lastSeenAt());
        repository.ping(student.getId(), now.plusSeconds(60));
        entityManager.flush(); entityManager.clear();
        assertEquals(now.plusSeconds(60), repository.findByStudentIds(List.of(student.getId())).getFirst().lastSeenAt());
    }
}
