package com.utp.quesale.suggestions.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class SuggestionsAccountPurger {
    private final EntityManager entityManager;

    public SuggestionsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        entityManager.createQuery("update SuggestionJpaEntity s set s.author = null where s.author.id = :id")
                .setParameter("id", event.studentId())
                .executeUpdate();
    }
}
