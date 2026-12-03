package com.utp.quesale.notifications.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class NotificationsAccountPurger {
    private final EntityManager entityManager;

    public NotificationsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        entityManager.createQuery("delete from NotificationJpaEntity n where n.recipient.id = :id or n.actorId = :id")
                .setParameter("id", event.studentId())
                .executeUpdate();
    }
}
