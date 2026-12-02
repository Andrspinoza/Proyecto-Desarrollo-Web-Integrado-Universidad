package com.utp.quesale.academics.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class AcademicsAccountPurger {
    private final EntityManager entityManager;

    public AcademicsAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from AcademicReportJpaEntity r where r.reporter.id = :id", id);
        run("delete from AcademicReportJpaEntity r where r.target = com.utp.quesale.academics.domain.valueobjects.ReportTarget.REVIEW and r.targetId in (select v.id from ReviewJpaEntity v where v.author.id = :id)", id);
        run("delete from AcademicReportJpaEntity r where r.target = com.utp.quesale.academics.domain.valueobjects.ReportTarget.MATERIAL and r.targetId in (select m.id from MaterialJpaEntity m where m.uploader.id = :id)", id);
        run("delete from ReviewJpaEntity v where v.author.id = :id", id);
        run("delete from MaterialJpaEntity m where m.uploader.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
