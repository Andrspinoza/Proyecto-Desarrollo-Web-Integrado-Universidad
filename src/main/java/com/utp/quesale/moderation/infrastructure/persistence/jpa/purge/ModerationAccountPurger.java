package com.utp.quesale.moderation.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class ModerationAccountPurger {
    private final EntityManager entityManager;

    public ModerationAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from BlockJpaEntity b where b.blocker.id = :id or b.blocked.id = :id", id);
        run("delete from ReportJpaEntity r where r.reporter.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
