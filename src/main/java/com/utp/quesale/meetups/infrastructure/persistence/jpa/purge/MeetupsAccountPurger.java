package com.utp.quesale.meetups.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class MeetupsAccountPurger {
    private final EntityManager entityManager;

    public MeetupsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from ParticipationJpaEntity p where p.student.id = :id or p.meetup.id in (select m.id from MeetupJpaEntity m where m.organizer.id = :id)", id);
        run("delete from MeetupJpaEntity m where m.organizer.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
