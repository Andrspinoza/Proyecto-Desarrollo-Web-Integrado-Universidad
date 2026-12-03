package com.utp.quesale.presence.infrastructure.persistence;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class PresenceAccountPurger {
    private final EntityManager entityManager;
    public PresenceAccountPurger(EntityManager entityManager) { this.entityManager = entityManager; }
    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        entityManager.createQuery("delete from StudentPresenceEntity p where p.studentId = :id").setParameter("id", event.studentId()).executeUpdate();
    }
}
