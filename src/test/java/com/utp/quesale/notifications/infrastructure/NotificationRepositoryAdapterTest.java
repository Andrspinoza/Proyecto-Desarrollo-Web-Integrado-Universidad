package com.utp.quesale.notifications.infrastructure;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import com.utp.quesale.notifications.infrastructure.persistence.jpa.adapters.NotificationRepositoryAdapter;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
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
@Import(NotificationRepositoryAdapter.class)
class NotificationRepositoryAdapterTest {
    private static final Instant NOW = Instant.parse("2026-12-03T12:00:00Z");

    @Autowired
    private NotificationRepositoryAdapter notifications;
    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("Guarda avisos, los lista del más nuevo al más viejo, cuenta los no leídos y los marca leídos")
    void savesListsAndMarksRead() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Avisos U");
        university.setEmailDomain("avisos.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        Long me = student(university, "a@avisos.edu", "20261201");
        Long other = student(university, "b@avisos.edu", "20261202");

        notifications.save(Notification.of(me, NotificationKind.CONNECTION_REQUEST, other, 5L, NOW));
        Notification message = notifications.save(Notification.of(me, NotificationKind.MESSAGE, other, null, NOW.plusSeconds(10)));
        message.repeat(NOW.plusSeconds(20));
        notifications.save(message);
        notifications.save(Notification.of(other, NotificationKind.MATCH, me, 5L, NOW));
        entityManager.flush();
        entityManager.clear();

        List<Notification> mine = notifications.findRecent(me, 10);
        assertEquals(2, mine.size());
        assertEquals(NotificationKind.MESSAGE, mine.get(0).getKind());
        assertEquals(2, mine.get(0).getCount());
        assertEquals(2, notifications.countUnread(me));
        notifications.markAllRead(me);
        entityManager.flush();
        entityManager.clear();
        assertEquals(0, notifications.countUnread(me));
        assertEquals(1, notifications.countUnread(other));
        assertTrue(notifications.findById(mine.get(1).getId()).orElseThrow().isRead());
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
