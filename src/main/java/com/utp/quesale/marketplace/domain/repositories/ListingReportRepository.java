package com.utp.quesale.marketplace.domain.repositories;

import com.utp.quesale.marketplace.domain.aggregates.ListingReport;

public interface ListingReportRepository {
    ListingReport save(ListingReport report);

    boolean exists(Long listingId, Long reporterId);

    long countByListing(Long listingId);
}
