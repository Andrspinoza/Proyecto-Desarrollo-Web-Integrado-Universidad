package com.utp.quesale.marketplace.domain.repositories;

import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;

import java.util.List;
import java.util.Optional;

public interface ListingRepository {
    Listing save(Listing listing);

    Optional<Listing> findById(Long id);

    List<Listing> findActive(Long universityId, ListingCategory category, int limit);

    List<Listing> findBySeller(Long sellerId, int limit);

    long countActiveBySeller(Long sellerId);
}
