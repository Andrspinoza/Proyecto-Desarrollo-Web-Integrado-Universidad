package com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingReportJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingReportJpaRepository extends JpaRepository<ListingReportJpaEntity, Long> {
    boolean existsByListing_IdAndReporter_Id(Long listingId, Long reporterId);

    long countByListing_Id(Long listingId);
}
