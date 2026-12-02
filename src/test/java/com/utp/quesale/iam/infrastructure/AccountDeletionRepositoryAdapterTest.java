package com.utp.quesale.iam.infrastructure;

import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.infrastructure.persistence.jpa.adapters.AccountDeletionRepositoryAdapter;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.iam.infrastructure.persistence.jpa.mappers.AccountDeletionPersistenceMapper;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({AccountDeletionRepositoryAdapter.class, AccountDeletionPersistenceMapper.class})
class AccountDeletionRepositoryAdapterTest {

    private static final Instant NOW = Instant.parse("2026-12-02T10:00:00Z");

    @Autowired
    private AccountDeletionRepositoryAdapter repository;

    @Autowired
    private EntityManager entityManager;

    private Long studentId;

    @BeforeEach
    void setUp() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Universidad Tecnológica del Perú");
        university.setEmailDomain("utp.edu.pe");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);

        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(UUID.randomUUID().toString());
        student.setUniversity(university);
        student.setEmail("camila@utp.edu.pe");
        student.setFirstName("Camila");
        student.setLastName("Quispe");
        student.setCreatedAt(NOW);
        entityManager.persist(student);
        entityManager.flush();
        studentId = student.getId();
    }

    @Test
    @DisplayName("La solicitud pendiente se guarda y se recupera por estudiante")
    void savesAndFindsThePendingRequest() {
        AccountDeletion saved = repository.save(AccountDeletion.request(studentId, Duration.ofDays(30), NOW));

        assertNotNull(saved.getId());
        AccountDeletion found = repository.findPendingByStudentId(studentId).orElseThrow();
        assertEquals(NOW.plus(Duration.ofDays(30)), found.getScheduledFor());
        assertEquals(AccountDeletion.Status.PENDING, found.getStatus());
    }

    @Test
    @DisplayName("Solo las solicitudes pendientes y vencidas salen como listas para borrar")
    void findsOnlyDueRequests() {
        AccountDeletion saved = repository.save(AccountDeletion.request(studentId, Duration.ofDays(30), NOW));

        assertTrue(repository.findDue(NOW.plus(Duration.ofDays(29))).isEmpty());
        assertEquals(1, repository.findDue(NOW.plus(Duration.ofDays(30))).size());

        saved.cancel(NOW.plusSeconds(10));
        repository.save(saved);

        assertTrue(repository.findDue(NOW.plus(Duration.ofDays(31))).isEmpty());
        assertTrue(repository.findPendingByStudentId(studentId).isEmpty());
    }
}
