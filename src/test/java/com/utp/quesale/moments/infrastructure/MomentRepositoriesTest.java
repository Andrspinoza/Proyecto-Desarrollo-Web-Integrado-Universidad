package com.utp.quesale.moments.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.aggregates.MomentView;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.moments.infrastructure.persistence.jpa.adapters.MomentPhotoRepositoryAdapter;
import com.utp.quesale.moments.infrastructure.persistence.jpa.adapters.MomentRepositoryAdapter;
import com.utp.quesale.moments.infrastructure.persistence.jpa.adapters.MomentViewRepositoryAdapter;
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
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({MomentRepositoryAdapter.class, MomentPhotoRepositoryAdapter.class, MomentViewRepositoryAdapter.class})
class MomentRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 1, 2, 3};

    @Autowired
    private MomentRepositoryAdapter moments;
    @Autowired
    private MomentPhotoRepositoryAdapter photos;
    @Autowired
    private MomentViewRepositoryAdapter views;
    @Autowired
    private EntityManager entityManager;

    private Long author;
    private Long viewer;

    @BeforeEach
    void setUp() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Momentos U");
        university.setEmailDomain("momentos.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        author = student(university, "a@momentos.edu", "20261201");
        viewer = student(university, "b@momentos.edu", "20261202");
    }

    @Test
    @DisplayName("Guarda un momento con su foto y los vuelve a leer completos")
    void savesMomentWithPhoto() {
        Moment saved = moments.save(Moment.ofPhoto(author, "Hoy en el campus", NOW));
        photos.save(saved.getId(), MomentPhoto.of(PNG));
        entityManager.flush();
        entityManager.clear();

        Moment read = moments.findById(saved.getId()).orElseThrow();

        assertEquals(author, read.getAuthorId());
        assertEquals("Hoy en el campus", read.getText());
        assertTrue(read.hasPhoto());
        assertEquals(NOW.plusSeconds(86_400), read.getExpiresAt());
        assertEquals("image/png", photos.findByMomentId(saved.getId()).orElseThrow().contentType());
        assertArrayEquals(PNG, photos.findByMomentId(saved.getId()).orElseThrow().data());
    }

    @Test
    @DisplayName("Lista solo los momentos activos, del más nuevo al más viejo, y cuenta los del autor")
    void listsOnlyActiveMoments() {
        moments.save(Moment.ofText(author, "Viejo", NOW.minusSeconds(90_000)));
        Moment recent = moments.save(Moment.ofText(author, "Reciente", NOW.minusSeconds(3600)));
        Moment newest = moments.save(Moment.ofText(viewer, "Nuevo", NOW));
        entityManager.flush();
        entityManager.clear();

        List<Moment> active = moments.findActive(NOW, 10);

        assertEquals(List.of(newest.getId(), recent.getId()), active.stream().map(Moment::getId).toList());
        assertEquals(1, moments.countActiveByAuthor(author, NOW));
        assertEquals(1, moments.findActive(NOW, 1).size());
    }

    @Test
    @DisplayName("Guarda una vista, la actualiza sin duplicar la fila y reconoce lo ya visto")
    void savesAndUpdatesViews() {
        Moment moment = moments.save(Moment.ofText(author, "Hola", NOW));
        views.save(MomentView.first(moment.getId(), viewer, NOW));
        MomentView again = views.find(moment.getId(), viewer).orElseThrow();
        again.viewedAgain(NOW.plusSeconds(3600));
        views.save(again);
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, views.findByMomentId(moment.getId()).size());
        assertEquals(2, views.findByMomentId(moment.getId()).get(0).getTimes());
        assertEquals(Set.of(moment.getId()), views.momentIdsViewedBy(viewer, List.of(moment.getId(), 999L)));
        assertTrue(views.momentIdsViewedBy(author, List.of(moment.getId())).isEmpty());
        assertTrue(views.momentIdsViewedBy(viewer, List.of()).isEmpty());
    }

    @Test
    @DisplayName("Al expirar se borran los momentos vencidos con sus fotos y vistas, y los vigentes quedan")
    void deletesExpiredMomentsWithTheirData() {
        Moment old = moments.save(Moment.ofPhoto(author, null, NOW.minusSeconds(90_000)));
        photos.save(old.getId(), MomentPhoto.of(PNG));
        views.save(MomentView.first(old.getId(), viewer, NOW.minusSeconds(80_000)));
        Moment fresh = moments.save(Moment.ofText(author, "Vigente", NOW));
        entityManager.flush();
        entityManager.clear();

        int deleted = moments.deleteExpired(NOW);
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, deleted);
        assertTrue(moments.findById(old.getId()).isEmpty());
        assertTrue(photos.findByMomentId(old.getId()).isEmpty());
        assertTrue(views.findByMomentId(old.getId()).isEmpty());
        assertTrue(moments.findById(fresh.getId()).isPresent());
    }

    @Test
    @DisplayName("El autor puede borrar su momento y se van sus vistas")
    void deletesOneMoment() {
        Moment moment = moments.save(Moment.ofText(author, "Hola", NOW));
        views.save(MomentView.first(moment.getId(), viewer, NOW));
        entityManager.flush();
        entityManager.clear();

        moments.delete(moment.getId());
        entityManager.flush();
        entityManager.clear();

        assertTrue(moments.findById(moment.getId()).isEmpty());
        assertTrue(views.findByMomentId(moment.getId()).isEmpty());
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
