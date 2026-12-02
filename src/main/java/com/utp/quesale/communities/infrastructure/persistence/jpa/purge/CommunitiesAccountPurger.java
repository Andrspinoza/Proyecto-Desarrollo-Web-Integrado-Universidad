package com.utp.quesale.communities.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class CommunitiesAccountPurger {
    private final EntityManager entityManager;

    public CommunitiesAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from CommunityChatMessageJpaEntity m where m.author.id = :id or m.community.id in (select c.id from CommunityJpaEntity c where c.creator.id = :id)", id);
        run("delete from CommunityPostJpaEntity p where p.author.id = :id or p.community.id in (select c.id from CommunityJpaEntity c where c.creator.id = :id)", id);
        run("delete from MembershipJpaEntity m where m.student.id = :id or m.community.id in (select c.id from CommunityJpaEntity c where c.creator.id = :id)", id);
        run("delete from CommunityJpaEntity c where c.creator.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
