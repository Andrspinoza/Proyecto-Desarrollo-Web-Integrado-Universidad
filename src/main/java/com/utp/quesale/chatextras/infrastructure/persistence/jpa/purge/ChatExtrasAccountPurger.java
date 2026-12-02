package com.utp.quesale.chatextras.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class ChatExtrasAccountPurger {
    private final EntityManager entityManager;

    public ChatExtrasAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(10)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from ChatReactionJpaEntity r where r.reactor.id = :id", id);
        run("delete from ChatReactionJpaEntity r where r.target = com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget.MEDIA and r.targetId in (select m.id from ChatMediaJpaEntity m where m.sender.id = :id or m.recipient.id = :id)", id);
        run("delete from ChatMediaJpaEntity m where m.sender.id = :id or m.recipient.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
