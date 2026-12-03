package com.utp.quesale.notifications.application.services;

import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.repositories.NotificationRepository;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Map;

@Service
public class NotificationRecorder {
    static final String DESTINATION = "/queue/notifications";
    private static final Logger log = LoggerFactory.getLogger(NotificationRecorder.class);

    private final NotificationRepository notifications;
    private final SimpMessagingTemplate messaging;
    private final Clock clock;

    public NotificationRecorder(NotificationRepository notifications, SimpMessagingTemplate messaging, Clock clock) {
        this.notifications = notifications;
        this.messaging = messaging;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Long recipientId, NotificationKind kind, Long actorId, Long referenceId) {
        try {
            if (recipientId == null || recipientId.equals(actorId)) return;
            Notification existing = notifications.findRecent(recipientId, 30).stream()
                    .filter(n -> n.groupsWith(kind, actorId, referenceId))
                    .findFirst()
                    .orElse(null);
            if (existing != null) {
                existing.repeat(clock.instant());
                notifications.save(existing);
            } else {
                notifications.save(Notification.of(recipientId, kind, actorId, referenceId, clock.instant()));
            }
            messaging.convertAndSendToUser(String.valueOf(recipientId), DESTINATION,
                    Map.of("kind", kind.name(), "unread", notifications.countUnread(recipientId)));
        } catch (RuntimeException ex) {
            log.warn("No se pudo guardar el aviso {} para el estudiante {}: {}", kind, recipientId, ex.getMessage());
        }
    }
}
