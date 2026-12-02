package com.utp.quesale.confessions.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class ConfessionsAccountPurger {
    private final EntityManager entityManager;

    public ConfessionsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from ContentReportJpaEntity r where r.reporter.id = :id", id);
        run("delete from ContentReportJpaEntity r where r.target = com.utp.quesale.confessions.domain.valueobjects.ReportTarget.REPLY and r.targetId in (select p.id from ConfessionReplyJpaEntity p where p.author.id = :id or p.confession.author.id = :id)", id);
        run("delete from ContentReportJpaEntity r where r.target = com.utp.quesale.confessions.domain.valueobjects.ReportTarget.CONFESSION and r.targetId in (select c.id from ConfessionJpaEntity c where c.author.id = :id)", id);
        run("delete from ConfessionReplyJpaEntity p where p.author.id = :id or p.confession.id in (select c.id from ConfessionJpaEntity c where c.author.id = :id)", id);
        run("delete from ConfessionJpaEntity c where c.author.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
