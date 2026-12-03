package com.utp.quesale.marketplace.domain.repositories;

import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ListingPhotoRepository {
    void lockListing(Long listingId);
    void add(ListingPhoto photo, int position);

    long countByListing(Long listingId);

    Map<Long, List<String>> keysByListings(Collection<Long> listingIds);

    Optional<ListingPhoto> findByKey(String key);

    boolean delete(Long listingId, String key);
}
