package com.utp.quesale.notifications.domain.repositories;

import com.utp.quesale.notifications.domain.aggregates.Notification;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository {
    Notification save(Notification notification);

    Optional<Notification> findById(Long id);

    List<Notification> findRecent(Long recipientId, int limit);

    long countUnread(Long recipientId);

    void markAllRead(Long recipientId);
}
