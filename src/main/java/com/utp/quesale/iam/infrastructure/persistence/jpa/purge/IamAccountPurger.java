package com.utp.quesale.iam.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class IamAccountPurger {
    private final EntityManager entityManager;

    public IamAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(80)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from EmailVerificationJpaEntity v where v.student.id = :id", id);
        run("delete from PasswordResetEntity r where r.studentId = :id", id);
        run("delete from AccountEntity a where a.studentId = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
