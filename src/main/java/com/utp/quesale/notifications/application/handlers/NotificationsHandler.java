package com.utp.quesale.notifications.application.handlers;

import com.utp.quesale.notifications.domain.aggregates.Notification;
import com.utp.quesale.notifications.domain.repositories.NotificationRepository;
import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationsHandler {
    public static final int LIMIT = 50;

    public record NotificationDto(Long id, NotificationKind kind, Long actorId, String actorName, String actorPhotoKey,
                                  boolean blurred, Long referenceId, int count, boolean read, Instant createdAt) {
    }

    public record InboxDto(long unread, List<NotificationDto> items) {
    }

    public static class NotificationNotFoundException extends ResourceNotFoundException {
        public NotificationNotFoundException(Long id) {
            super("Notification not found: " + id);
        }
    }

    private final NotificationRepository notifications;
    private final ProfilesContextFacade profiles;
    private final SubscriptionsContextFacade subscriptions;

    public NotificationsHandler(NotificationRepository notifications, ProfilesContextFacade profiles,
                                SubscriptionsContextFacade subscriptions) {
        this.notifications = notifications;
        this.profiles = profiles;
        this.subscriptions = subscriptions;
    }

    @Transactional(readOnly = true)
    public InboxDto inbox(Long studentId) {
        boolean premium = subscriptions.seesWhoLikesYou(studentId);
        List<NotificationDto> items = notifications.findRecent(studentId, LIMIT).stream()
                .map(n -> toDto(n, premium))
                .toList();
        return new InboxDto(notifications.countUnread(studentId), items);
    }

    @Transactional
    public void markAllRead(Long studentId) {
        notifications.markAllRead(studentId);
    }

    @Transactional
    public void markRead(Long studentId, Long notificationId) {
        Notification notification = notifications.findById(notificationId)
                .filter(n -> n.getRecipientId().equals(studentId))
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
        notification.markRead();
        notifications.save(notification);
    }

    private NotificationDto toDto(Notification n, boolean premium) {
        Long actor = n.getActorId();
        boolean hidden = actor != null && n.getKind().hidesActor()
                && !(n.getKind() == NotificationKind.PROFILE_VIEW && premium);
        if (actor == null || hidden) {
            String hint = hidden && n.getKind() == NotificationKind.PROFILE_VIEW
                    ? profiles.firstNameOfStudent(actor).filter(name -> !name.isBlank()).map(name -> name.charAt(0) + "…").orElse(null)
                    : null;
            return new NotificationDto(n.getId(), n.getKind(), null, hint, null, hidden, n.getReferenceId(), n.getCount(),
                    n.isRead(), n.getCreatedAt());
        }
        return new NotificationDto(n.getId(), n.getKind(), actor, profiles.firstNameOfStudent(actor).orElse(""),
                profiles.photoKeyOfStudent(actor).orElse(null), false, n.getReferenceId(), n.getCount(), n.isRead(),
                n.getCreatedAt());
    }
}
