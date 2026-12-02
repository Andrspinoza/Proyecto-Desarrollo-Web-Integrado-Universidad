package com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.marketplace.domain.aggregates.ListingReport;
import com.utp.quesale.marketplace.domain.repositories.ListingReportRepository;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingJpaEntity;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingReportJpaEntity;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories.ListingReportJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class ListingReportRepositoryAdapter implements ListingReportRepository {
    private final ListingReportJpaRepository repository;
    private final EntityManager entityManager;

    public ListingReportRepositoryAdapter(ListingReportJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ListingReport save(ListingReport report) {
        ListingReportJpaEntity entity = new ListingReportJpaEntity();
        entity.setId(report.getId());
        entity.setListing(entityManager.getReference(ListingJpaEntity.class, report.getListingId()));
        entity.setReporter(entityManager.getReference(StudentJpaEntity.class, report.getReporterId()));
        entity.setReason(report.getReason());
        entity.setDetails(report.getDetails());
        entity.setCreatedAt(report.getCreatedAt());
        ListingReportJpaEntity saved = repository.save(entity);
        return new ListingReport(saved.getId(), report.getListingId(), report.getReporterId(), saved.getReason(),
                saved.getDetails(), saved.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean exists(Long listingId, Long reporterId) {
        return repository.existsByListing_IdAndReporter_Id(listingId, reporterId);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByListing(Long listingId) {
        return repository.countByListing_Id(listingId);
    }
}
