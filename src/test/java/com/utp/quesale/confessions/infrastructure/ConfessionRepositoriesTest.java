package com.utp.quesale.confessions.infrastructure;

import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.aggregates.ContentReport;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters.ConfessionRepositoryAdapter;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters.ContentReportRepositoryAdapter;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters.ReplyRepositoryAdapter;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ConfessionRepositoryAdapter.class, ReplyRepositoryAdapter.class, ContentReportRepositoryAdapter.class})
class ConfessionRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Autowired
    private ConfessionRepositoryAdapter confessions;
    @Autowired
    private ReplyRepositoryAdapter replies;
    @Autowired
    private ContentReportRepositoryAdapter reports;
    @Autowired
    private EntityManager entityManager;

    private UniversityJpaEntity university;
    private UniversityJpaEntity other;
    private Long author;
    private Long reader;

    @BeforeEach
    void setUp() {
        university = university("Confesiones U", "confesiones.edu");
        other = university("Otra U", "otra.edu");
        author = student(university, "a@confesiones.edu", "20261201");
        reader = student(university, "b@confesiones.edu", "20261202");
    }

    @Test
    @DisplayName("Guarda y lee una confesión, y lista solo las activas de la universidad, las más nuevas primero")
    void savesAndListsByUniversity() {
        Confession old = confessions.save(Confession.publish(university.getId(), author, "Una confesión más vieja", NOW));
        Confession recent = confessions.save(Confession.publish(university.getId(), reader, "Una confesión más nueva", NOW.plusSeconds(60)));
        Confession hidden = confessions.save(Confession.publish(university.getId(), author, "Una confesión oculta aquí", NOW));
        hidden.hide();
        confessions.save(hidden);
        Long outsider = student(other, "c@otra.edu", "20261203");
        confessions.save(Confession.publish(other.getId(), outsider, "Una confesión de otra universidad", NOW));
        entityManager.flush();
        entityManager.clear();

        List<Confession> feed = confessions.findActive(university.getId(), 10);

        assertEquals(List.of(recent.getId(), old.getId()), feed.stream().map(Confession::getId).toList());
        assertEquals(ContentStatus.HIDDEN, confessions.findById(hidden.getId()).orElseThrow().getStatus());
        assertEquals(1, confessions.findActive(university.getId(), 1).size());
    }

    @Test
    @DisplayName("Cuenta las confesiones del autor desde una fecha")
    void countsByAuthorSince() {
        confessions.save(Confession.publish(university.getId(), author, "Una confesión de ayer mismo", NOW.minusSeconds(100_000)));
        confessions.save(Confession.publish(university.getId(), author, "Una confesión de hoy mismo", NOW));
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, confessions.countByAuthorSince(author, NOW.minusSeconds(86_400)));
        assertEquals(0, confessions.countByAuthorSince(reader, NOW.minusSeconds(86_400)));
    }

    @Test
    @DisplayName("Guarda respuestas anónimas y reveladas, las lista y cuenta solo las activas")
    void savesReplies() {
        Confession confession = confessions.save(Confession.publish(university.getId(), author, "Una confesión con respuestas", NOW));
        replies.save(ConfessionReply.write(confession, reader, "Ánimo, todo saldrá bien", false, NOW));
        replies.save(ConfessionReply.write(confession, author, "Soy yo, gracias por todo", true, NOW.plusSeconds(5)));
        ConfessionReply bad = replies.save(ConfessionReply.write(confession, reader, "Otra respuesta mala", false, NOW));
        bad.hide();
        replies.save(bad);
        entityManager.flush();
        entityManager.clear();

        List<ConfessionReply> list = replies.findActiveByConfession(confession.getId(), 10);

        assertEquals(2, list.size());
        assertFalse(list.get(0).isRevealed());
        assertTrue(list.get(1).isRevealed());
        assertEquals(Map.of(confession.getId(), 2L), replies.countActiveByConfessions(List.of(confession.getId())));
        assertTrue(replies.countActiveByConfessions(List.of()).isEmpty());
    }

    @Test
    @DisplayName("Guarda reportes, detecta al que ya reportó y cuenta por objetivo")
    void savesReports() {
        Confession confession = confessions.save(Confession.publish(university.getId(), author, "Una confesión reportada", NOW));
        reports.save(new ContentReport(null, ReportTarget.CONFESSION, confession.getId(), reader, ReportReason.HARASSMENT, NOW));
        entityManager.flush();
        entityManager.clear();

        assertTrue(reports.exists(ReportTarget.CONFESSION, confession.getId(), reader));
        assertFalse(reports.exists(ReportTarget.REPLY, confession.getId(), reader));
        assertEquals(1, reports.count(ReportTarget.CONFESSION, confession.getId()));
    }

    private UniversityJpaEntity university(String name, String domain) {
        UniversityJpaEntity entity = new UniversityJpaEntity();
        entity.setName(name);
        entity.setEmailDomain(domain);
        entity.setActive(true);
        entity.setCreatedAt(NOW);
        entityManager.persist(entity);
        return entity;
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
