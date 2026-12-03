package com.utp.quesale.marketplace.infrastructure.persistence.jpa.purge;

import com.utp.quesale.iam.domain.events.StudentAccountDeletedEvent;
import jakarta.persistence.EntityManager;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
public class MarketplaceAccountPurger {
    private final EntityManager entityManager;

    public MarketplaceAccountPurger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @EventListener
    @Order(20)
    public void on(StudentAccountDeletedEvent event) {
        Long id = event.studentId();
        run("delete from ListingReportJpaEntity r where r.reporter.id = :id or r.listing.id in (select l.id from ListingJpaEntity l where l.seller.id = :id)", id);
        run("delete from ListingPhotoJpaEntity p where p.listing.id in (select l.id from ListingJpaEntity l where l.seller.id = :id)", id);
        run("delete from ListingJpaEntity l where l.seller.id = :id", id);
    }

    private void run(String jpql, Long id) {
        entityManager.createQuery(jpql).setParameter("id", id).executeUpdate();
    }
}
