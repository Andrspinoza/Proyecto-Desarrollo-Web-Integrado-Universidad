package com.utp.quesale.academics.infrastructure;

import com.utp.quesale.academics.domain.aggregates.AcademicReport;
import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.domain.valueobjects.MaterialKind;
import com.utp.quesale.academics.domain.valueobjects.ReportReason;
import com.utp.quesale.academics.domain.valueobjects.ReportTarget;
import com.utp.quesale.academics.infrastructure.persistence.jpa.adapters.AcademicReportRepositoryAdapter;
import com.utp.quesale.academics.infrastructure.persistence.jpa.adapters.CourseRepositoryAdapter;
import com.utp.quesale.academics.infrastructure.persistence.jpa.adapters.MaterialRepositoryAdapter;
import com.utp.quesale.academics.infrastructure.persistence.jpa.adapters.ProfessorRepositoryAdapter;
import com.utp.quesale.academics.infrastructure.persistence.jpa.adapters.ReviewRepositoryAdapter;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({CourseRepositoryAdapter.class, ProfessorRepositoryAdapter.class, MaterialRepositoryAdapter.class,
        ReviewRepositoryAdapter.class, AcademicReportRepositoryAdapter.class})
class AcademicRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-02T12:00:00Z");
    private static final byte[] PDF = {'%', 'P', 'D', 'F', '-', '1', '.', '7'};

    @Autowired
    private CourseRepositoryAdapter courses;
    @Autowired
    private ProfessorRepositoryAdapter professors;
    @Autowired
    private MaterialRepositoryAdapter materials;
    @Autowired
    private ReviewRepositoryAdapter reviews;
    @Autowired
    private AcademicReportRepositoryAdapter reports;
    @Autowired
    private EntityManager entityManager;

    private Long university;
    private Long student;
    private Long other;

    @BeforeEach
    void setUp() {
        UniversityJpaEntity entity = new UniversityJpaEntity();
        entity.setName("Academica U");
        entity.setEmailDomain("academica.edu");
        entity.setActive(true);
        entity.setCreatedAt(NOW);
        entityManager.persist(entity);
        university = entity.getId();
        student = student(entity, "a@academica.edu", "20261201");
        other = student(entity, "b@academica.edu", "20261202");
    }

    @Test
    @DisplayName("Guarda cursos y profesores, los encuentra por nombre normalizado y los busca por parte del nombre")
    void catalog() {
        courses.save(CatalogEntry.create(university, "Cálculo I", NOW));
        courses.save(CatalogEntry.create(university, "Física General", NOW));
        CatalogEntry professor = professors.save(CatalogEntry.create(university, "Ramón Pérez", NOW));
        entityManager.flush();
        entityManager.clear();

        assertTrue(courses.findByName(university, "calculo i").isPresent());
        assertEquals(List.of("Cálculo I"), courses.search(university, "calc", 10).stream().map(CatalogEntry::getName).toList());
        assertEquals(2, courses.search(university, "", 10).size());
        assertEquals(professor.getId(), professors.findByName(university, "ramon perez").orElseThrow().getId());
        assertEquals("Ramón Pérez", professors.findById(professor.getId()).orElseThrow().getName());
    }

    @Test
    @DisplayName("Guarda material con su archivo, lo filtra por curso y profesor, y al retirarlo deja de listarse")
    void materials() {
        CatalogEntry calculo = courses.save(CatalogEntry.create(university, "Cálculo I", NOW));
        CatalogEntry fisica = courses.save(CatalogEntry.create(university, "Física", NOW));
        CatalogEntry profesor = professors.save(CatalogEntry.create(university, "Ramón Pérez", NOW));
        StudyMaterial apuntes = materials.save(StudyMaterial.share(university, calculo.getId(), profesor.getId(), student,
                MaterialKind.NOTES, "Apuntes de límites", "", PDF, NOW), PDF);
        materials.save(StudyMaterial.share(university, fisica.getId(), null, student, MaterialKind.SUMMARY, "Resumen", "", PDF, NOW), PDF);
        entityManager.flush();
        entityManager.clear();

        assertEquals(2, materials.findActive(university, null, null, 10).size());
        assertEquals(1, materials.findActive(university, calculo.getId(), null, 10).size());
        assertEquals(1, materials.findActive(university, null, profesor.getId(), 10).size());
        assertArrayEquals(PDF, materials.fileOf(apuntes.getId()).orElseThrow());
        StudyMaterial loaded = materials.findById(apuntes.getId()).orElseThrow();
        loaded.remove(student);
        materials.update(loaded);
        entityManager.flush();
        entityManager.clear();
        assertEquals(ContentStatus.REMOVED, materials.findById(apuntes.getId()).orElseThrow().getStatus());
        assertEquals(1, materials.findActive(university, null, null, 10).size());
    }

    @Test
    @DisplayName("Guarda reseñas, detecta si el autor ya opino y lista solo las activas")
    void reviewsAndReports() {
        CatalogEntry profesor = professors.save(CatalogEntry.create(university, "Ramón Pérez", NOW));
        ProfessorReview first = reviews.save(ProfessorReview.write(profesor.getId(), null, student, 5, 3, "Explica muy bien la teoria", NOW));
        ProfessorReview hidden = ProfessorReview.write(profesor.getId(), null, other, 2, 4, "Califica muy duro siempre", NOW);
        hidden.hide();
        reviews.save(hidden);
        reports.save(new AcademicReport(null, ReportTarget.REVIEW, first.getId(), other, ReportReason.OFFENSIVE, NOW));
        entityManager.flush();
        entityManager.clear();

        assertTrue(reviews.existsByAuthor(profesor.getId(), student));
        assertEquals(1, reviews.findActiveByProfessor(profesor.getId(), 10).size());
        assertEquals(1, reviews.findActiveByUniversity(university, 10).size());
        assertTrue(reports.exists(ReportTarget.REVIEW, first.getId(), other));
        assertEquals(1, reports.count(ReportTarget.REVIEW, first.getId()));
        assertEquals(0, reports.count(ReportTarget.MATERIAL, first.getId()));
    }

    private Long student(UniversityJpaEntity university, String email, String recordId) {
        StudentJpaEntity entity = new StudentJpaEntity();
        entity.setRecordId(recordId);
        entity.setUniversity(university);
        entity.setEmail(email);
        entity.setFirstName("Estudiante");
        entity.setLastName("Prueba");
        entity.setCreatedAt(NOW);
        entityManager.persist(entity);
        return entity.getId();
    }
}
