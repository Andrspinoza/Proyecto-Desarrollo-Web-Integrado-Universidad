package com.utp.quesale.marketplace.application.handlers.commands;

import com.utp.quesale.marketplace.application.commands.ManageListingCommand;
import com.utp.quesale.marketplace.application.commands.PublishListingCommand;
import com.utp.quesale.marketplace.application.commands.ReportListingCommand;
import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.application.services.ListingAccess;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.aggregates.ListingReport;
import com.utp.quesale.marketplace.domain.exceptions.AlreadyReportedException;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotFoundException;
import com.utp.quesale.marketplace.domain.exceptions.TooManyListingsException;
import com.utp.quesale.marketplace.domain.repositories.ListingReportRepository;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class ListingCommandHandler {
    public static final int MAX_ACTIVE_PER_SELLER = 20;
    public static final int REPORTS_TO_HIDE = 3;

    private final ListingRepository listings;
    private final ListingReportRepository reports;
    private final ProfilesContextFacade profiles;
    private final ListingAccess access;
    private final FeatureFlags features;
    private final Clock clock;

    public ListingCommandHandler(ListingRepository listings, ListingReportRepository reports, ProfilesContextFacade profiles,
                                 ListingAccess access, FeatureFlags features, Clock clock) {
        this.listings = listings;
        this.reports = reports;
        this.profiles = profiles;
        this.access = access;
        this.features = features;
        this.clock = clock;
    }

    @Transactional
    public ListingDto publish(PublishListingCommand command) {
        features.require(Feature.MARKETPLACE);
        Long universityId = profiles.universityOfStudent(command.sellerId())
                .orElseThrow(() -> new ListingNotFoundException(command.sellerId()));
        if (listings.countActiveBySeller(command.sellerId()) >= MAX_ACTIVE_PER_SELLER)
            throw new TooManyListingsException(MAX_ACTIVE_PER_SELLER);
        Listing saved = listings.save(Listing.publish(command.sellerId(), universityId, command.category(), command.title(),
                command.description(), command.priceCents(), clock.instant()));
        return access.toDto(saved, command.sellerId());
    }

    @Transactional
    public ListingDto markSold(ManageListingCommand command) {
        features.require(Feature.MARKETPLACE);
        Listing listing = listings.findById(command.listingId()).orElseThrow(() -> new ListingNotFoundException(command.listingId()));
        listing.markSold(command.requesterId(), clock.instant());
        return access.toDto(listings.save(listing), command.requesterId());
    }

    @Transactional
    public void remove(ManageListingCommand command) {
        features.require(Feature.MARKETPLACE);
        Listing listing = listings.findById(command.listingId()).orElseThrow(() -> new ListingNotFoundException(command.listingId()));
        listing.remove(command.requesterId(), clock.instant());
        listings.save(listing);
    }

    @Transactional
    public void report(ReportListingCommand command) {
        Listing listing = access.visibleTo(new GetListingQuery(command.listingId(), command.reporterId()));
        if (listing.isSoldBy(command.reporterId())) throw new IllegalArgumentException("You cannot report your own listing");
        if (reports.exists(listing.getId(), command.reporterId())) throw new AlreadyReportedException();
        Instant now = clock.instant();
        reports.save(new ListingReport(null, listing.getId(), command.reporterId(), command.reason(), command.details(), now));
        if (reports.countByListing(listing.getId()) >= REPORTS_TO_HIDE) {
            listing.hide(now);
            listings.save(listing);
        }
    }
}
