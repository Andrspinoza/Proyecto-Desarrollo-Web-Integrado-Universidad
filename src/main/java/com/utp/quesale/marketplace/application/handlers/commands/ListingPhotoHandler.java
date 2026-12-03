package com.utp.quesale.marketplace.application.handlers.commands;

import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotFoundException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.TooManyListingPhotosException;
import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import com.utp.quesale.marketplace.domain.exceptions.ListingPhotoNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListingPhotoHandler {
    private final ListingRepository listings;
    private final ListingPhotoRepository photos;
    private final FeatureFlags features;

    public ListingPhotoHandler(ListingRepository listings, ListingPhotoRepository photos, FeatureFlags features) {
        this.listings = listings;
        this.photos = photos;
        this.features = features;
    }

    @Transactional
    public String add(Long sellerId, Long listingId, byte[] bytes) {
        features.require(Feature.MARKETPLACE);
        photos.lockListing(listingId);
        Listing listing = listings.findById(listingId).orElseThrow(() -> new ListingNotFoundException(listingId));
        if (!listing.isSoldBy(sellerId)) throw new ListingNotYoursException(listingId);
        if (!listing.isOpen()) throw new IllegalStateException("The listing is not active");
        long count = photos.countByListing(listingId);
        if (count >= 4) throw new TooManyListingPhotosException(4);
        ListingPhoto photo = ListingPhoto.create(listingId, bytes);
        photos.add(photo, (int) count);
        return photo.key();
    }

    @Transactional
    public void remove(Long sellerId, Long listingId, String key) {
        features.require(Feature.MARKETPLACE);
        photos.lockListing(listingId);
        Listing listing = listings.findById(listingId).orElseThrow(() -> new ListingNotFoundException(listingId));
        if (!listing.isSoldBy(sellerId)) throw new ListingNotYoursException(listingId);
        if (!photos.delete(listingId, key)) throw new ListingPhotoNotFoundException();
    }
}
