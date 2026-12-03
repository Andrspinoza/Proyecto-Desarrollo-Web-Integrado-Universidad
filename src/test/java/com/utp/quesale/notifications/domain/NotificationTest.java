package com.utp.quesale.notifications.domain;

import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {
    private static final Instant NOW = Instant.parse("2026-12-03T12:00:00Z");

    @Test
    @DisplayName("Un aviso nuevo llega sin leer y nadie recibe avisos de lo que hizo el mismo")
    void newNotification() {
        Notification n = Notification.of(1L, NotificationKind.CONNECTION_REQUEST, 2L, 10L, NOW);

        assertFalse(n.isRead());
        assertEquals(1, n.getCount());
        assertThrows(IllegalArgumentException.class, () -> Notification.of(1L, NotificationKind.MESSAGE, 1L, null, NOW));
        assertThrows(IllegalArgumentException.class, () -> Notification.of(0L, NotificationKind.MESSAGE, 2L, null, NOW));
    }

    @Test
    @DisplayName("Mensajes de la misma persona se agrupan mientras no se lean; las solicitudes nunca se agrupan")
    void grouping() {
        Notification message = Notification.of(1L, NotificationKind.MESSAGE, 2L, null, NOW);

        assertTrue(message.groupsWith(NotificationKind.MESSAGE, 2L, null));
        assertFalse(message.groupsWith(NotificationKind.MESSAGE, 3L, null));
        message.repeat(NOW.plusSeconds(60));
        assertEquals(2, message.getCount());
        assertEquals(NOW.plusSeconds(60), message.getCreatedAt());
        message.markRead();
        assertFalse(message.groupsWith(NotificationKind.MESSAGE, 2L, null));
        assertFalse(Notification.of(1L, NotificationKind.CONNECTION_REQUEST, 2L, 5L, NOW)
                .groupsWith(NotificationKind.CONNECTION_REQUEST, 2L, 5L));
    }

    @Test
    @DisplayName("Las visitas al perfil y las respuestas a confesiones ocultan a quien las hizo")
    void anonymousKinds() {
        assertTrue(NotificationKind.PROFILE_VIEW.hidesActor());
        assertTrue(NotificationKind.CONFESSION_REPLY.hidesActor());
        assertFalse(NotificationKind.MATCH.hidesActor());
    }
}
