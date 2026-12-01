package com.utp.quesale.profiles.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.domain.aggregates.ProfileVisit;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.adapters.ProfileVisitRepositoryAdapter;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(ProfileVisitRepositoryAdapter.class)
class ProfileVisitRepositoryAdapterTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Autowired
    private ProfileVisitRepositoryAdapter repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Guarda una visita y actualiza el contador sin duplicar la fila")
    void savesAndUpdatesVisits() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Visitas U");
        university.setEmailDomain("visitas.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        Long viewer = student(university, "v@visitas.edu", "20261201");
        Long viewed = student(university, "w@visitas.edu", "20261202");

        repository.save(ProfileVisit.first(viewer, viewed, NOW));
        ProfileVisit again = repository.find(viewer, viewed).orElseThrow();
        again.viewedAgain(NOW.plusSeconds(3600));
        repository.save(again);
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, repository.findByViewedId(viewed).size());
        assertEquals(2, repository.findByViewedId(viewed).get(0).getTimes());
    }

    private Long student(UniversityJpaEntity university, String email, String recordId) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(recordId);
        student.setUniversity(university);
        student.setEmail(email);
        student.setFirstName("Estudiante");
        student.setLastName("Prueba");
        student.setCreatedAt(NOW);
        entityManager.persist(student);
        return student.getId();
    }
}
