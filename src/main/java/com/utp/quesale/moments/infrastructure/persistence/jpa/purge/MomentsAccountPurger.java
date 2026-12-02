package com.utp.quesale.moments.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class MomentsAccountPurger {
    private final EntityManager entityManager;

    public MomentsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from MomentViewJpaEntity v where v.viewer.id = :id or v.moment.id in (select m.id from MomentJpaEntity m where m.author.id = :id)", id);
        run("delete from MomentPhotoJpaEntity p where p.momentId in (select m.id from MomentJpaEntity m where m.author.id = :id)", id);
        run("delete from MomentJpaEntity m where m.author.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
