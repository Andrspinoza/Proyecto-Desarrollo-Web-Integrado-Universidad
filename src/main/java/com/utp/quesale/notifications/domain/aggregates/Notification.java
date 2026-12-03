package com.utp.quesale.notifications.domain.aggregates;

import com.utp.quesale.notifications.domain.valueobjects.NotificationKind;

import java.time.Instant;

public class Notification {
    private final Long id;
    private final Long recipientId;
    private final NotificationKind kind;
    private final Long actorId;
    private final Long referenceId;
    private int count;
    private boolean read;
    private Instant createdAt;

    public Notification(Long id, Long recipientId, NotificationKind kind, Long actorId, Long referenceId, int count,
                        boolean read, Instant createdAt) {
        if (recipientId == null || recipientId <= 0) throw new IllegalArgumentException("Recipient id must be positive");
        if (kind == null || createdAt == null) throw new IllegalArgumentException("Kind and date are required");
        if (count < 1) throw new IllegalArgumentException("A notification counts at least once");
        if (actorId != null && actorId.equals(recipientId)) throw new IllegalArgumentException("Nobody is notified of their own actions");
        this.id = id;
        this.recipientId = recipientId;
        this.kind = kind;
        this.actorId = actorId;
        this.referenceId = referenceId;
        this.count = count;
        this.read = read;
        this.createdAt = createdAt;
    }

    public static Notification of(Long recipientId, NotificationKind kind, Long actorId, Long referenceId, Instant now) {
        return new Notification(null, recipientId, kind, actorId, referenceId, 1, false, now);
    }

    public void repeat(Instant now) {
        count++;
        read = false;
        createdAt = now;
    }

    public void markRead() {
        read = true;
    }

    public boolean groupsWith(NotificationKind otherKind, Long otherActor, Long otherReference) {
        if (read || kind != otherKind || !kind.groups()) return false;
        return java.util.Objects.equals(actorId, otherActor) && java.util.Objects.equals(referenceId, otherReference);
    }

    public Long getId() { return id; }
    public Long getRecipientId() { return recipientId; }
    public NotificationKind getKind() { return kind; }
    public Long getActorId() { return actorId; }
    public Long getReferenceId() { return referenceId; }
    public int getCount() { return count; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }
}
