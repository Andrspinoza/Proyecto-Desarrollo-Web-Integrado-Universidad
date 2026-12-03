package com.utp.quesale.marketplace.application.services;

import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotFoundException;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import java.util.List;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;

@Service
public class ListingAccess {
    private final ListingRepository listings;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;
    private final FeatureFlags features;
    private final ListingPhotoRepository photos;

    public ListingAccess(ListingRepository listings, ModerationContextFacade moderation, ProfilesContextFacade profiles,
                         FeatureFlags features, ListingPhotoRepository photos) {
        this.listings = listings;
        this.moderation = moderation;
        this.profiles = profiles;
        this.features = features;
        this.photos = photos;
    }

    public Listing visibleTo(GetListingQuery query) {
        features.require(Feature.MARKETPLACE);
        Listing listing = listings.findById(query.listingId()).orElseThrow(() -> new ListingNotFoundException(query.listingId()));
        if (listing.isSoldBy(query.viewerId())) return listing;
        boolean sameUniversity = profiles.universityOfStudent(query.viewerId()).map(listing.getUniversityId()::equals).orElse(false);
        if (!listing.isOpen() || !sameUniversity || moderation.isBlocked(query.viewerId(), listing.getSellerId()))
            throw new ListingNotFoundException(query.listingId());
        return listing;
    }

    public ListingDto toDto(Listing listing, Long viewerId) {
        return new ListingDto(listing.getId(), listing.getSellerId(),
                profiles.firstNameOfStudent(listing.getSellerId()).orElse(""), listing.getCategory(), listing.getTitle(),
                listing.getDescription(), listing.getPriceCents(), listing.getStatus(), listing.isSoldBy(viewerId),
                listing.getCreatedAt(), listing.hashtags(), photos.keysByListings(List.of(listing.getId()))
                .getOrDefault(listing.getId(), List.of()).stream().map(key -> "/api/v1/listing-photos/" + key).toList());
    }
}
