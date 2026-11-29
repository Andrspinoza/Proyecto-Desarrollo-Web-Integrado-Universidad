package com.utp.quesale.subscriptions.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.SubscriptionStatus;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.adapters.SubscriptionRepositoryAdapter;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers.SubscriptionPersistenceMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({SubscriptionRepositoryAdapter.class, SubscriptionPersistenceMapper.class})
class SubscriptionRepositoryAdapterTest {
    private static final Instant NOW = Instant.parse("2026-11-29T12:00:00Z");

    @Autowired
    private SubscriptionRepositoryAdapter repository;

    @Autowired
    private EntityManager entityManager;

    private Long newStudent() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Planes U " + UUID.randomUUID());
        university.setEmailDomain(UUID.randomUUID() + ".planes.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(UUID.randomUUID().toString());
        student.setUniversity(university);
        student.setEmail("ana-" + UUID.randomUUID() + "@planes.edu");
        student.setFirstName("Ana");
        student.setLastName("Quispe");
        student.setCreatedAt(NOW);
        entityManager.persist(student);
        entityManager.flush();
        return student.getId();
    }

    @Test
    void savesAndReturnsTheLatestSubscriptionOfTheStudent() {
        Long studentId = newStudent();
        assertTrue(repository.findLatestByStudentId(studentId).isEmpty());

        Subscription first = repository.save(Subscription.start(studentId, Plan.CAMPUS, NOW));
        first.cancel(NOW.plusSeconds(60));
        repository.save(first);
        repository.save(Subscription.start(studentId, Plan.CAMPUS_PRO, NOW.plusSeconds(120)));

        Subscription latest = repository.findLatestByStudentId(studentId).orElseThrow();
        assertEquals(Plan.CAMPUS_PRO, latest.getPlan());
        assertEquals(SubscriptionStatus.ACTIVE, latest.getStatus());
        assertEquals(NOW.plusSeconds(120).plus(Subscription.PERIOD), latest.getEndsAt());
        assertTrue(latest.isActiveAt(NOW.plusSeconds(180)));
    }
}
