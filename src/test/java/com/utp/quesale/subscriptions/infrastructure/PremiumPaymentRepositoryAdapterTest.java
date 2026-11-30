package com.utp.quesale.subscriptions.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.adapters.PremiumPaymentRepositoryAdapter;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers.PremiumPaymentPersistenceMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({PremiumPaymentRepositoryAdapter.class, PremiumPaymentPersistenceMapper.class})
class PremiumPaymentRepositoryAdapterTest {
    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");

    @Autowired
    private PremiumPaymentRepositoryAdapter repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Guarda los pagos del estudiante y los lista del más reciente al más antiguo")
    void savesAndListsPayments() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Pagos U");
        university.setEmailDomain("pagos.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId("20261130");
        student.setUniversity(university);
        student.setEmail("ana@pagos.edu");
        student.setFirstName("Ana");
        student.setLastName("Quispe");
        student.setCreatedAt(NOW);
        entityManager.persist(student);

        repository.save(PremiumPayment.record(student.getId(), Plan.CAMPUS, "chr_test_1", NOW));
        repository.save(PremiumPayment.record(student.getId(), Plan.CAMPUS, "chr_test_2", NOW.plusSeconds(60)));
        entityManager.flush();
        entityManager.clear();

        List<PremiumPayment> found = repository.findByStudentId(student.getId());
        assertEquals(List.of("chr_test_2", "chr_test_1"), found.stream().map(PremiumPayment::getChargeId).toList());
        assertEquals(500, found.get(0).getAmountInCents());
        assertEquals(Plan.CAMPUS, found.get(0).getPlan());
    }
}
