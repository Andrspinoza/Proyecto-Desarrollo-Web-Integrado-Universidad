package com.utp.quesale.marketplace.application.handlers.queries;

import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.application.queries.GetListingQuery;
import com.utp.quesale.marketplace.application.queries.MyListingsQuery;
import com.utp.quesale.marketplace.application.queries.SearchListingsQuery;
import com.utp.quesale.marketplace.application.services.ListingAccess;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.services.ProhibitedContentPolicy;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ListingQueryHandler {
    public static final int CANDIDATES = 200;
    public static final int RESULTS = 60;

    private final ListingRepository listings;
    private final ListingAccess access;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;
    private final FeatureFlags features;

    public ListingQueryHandler(ListingRepository listings, ListingAccess access, ModerationContextFacade moderation,
                               ProfilesContextFacade profiles, FeatureFlags features) {
        this.listings = listings;
        this.access = access;
        this.moderation = moderation;
        this.profiles = profiles;
        this.features = features;
    }

    @Transactional(readOnly = true)
    public List<ListingDto> handle(SearchListingsQuery query) {
        features.require(Feature.MARKETPLACE);
        Long universityId = profiles.universityOfStudent(query.viewerId()).orElse(null);
        if (universityId == null) return List.of();
        String text = query.text() == null ? "" : ProhibitedContentPolicy.normalize(query.text());
        Map<Long, Boolean> blocked = new HashMap<>();
        return listings.findActive(universityId, query.category(), CANDIDATES).stream()
                .filter(l -> l.isSoldBy(query.viewerId()) || !blocked.computeIfAbsent(l.getSellerId(),
                        seller -> moderation.isBlocked(query.viewerId(), seller)))
                .filter(l -> text.isEmpty() || ProhibitedContentPolicy.normalize(l.getTitle() + " " + l.getDescription()).contains(text))
                .limit(RESULTS)
                .map(l -> access.toDto(l, query.viewerId()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ListingDto handle(GetListingQuery query) {
        return access.toDto(access.visibleTo(query), query.viewerId());
    }

    @Transactional(readOnly = true)
    public List<ListingDto> handle(MyListingsQuery query) {
        features.require(Feature.MARKETPLACE);
        return listings.findBySeller(query.sellerId(), RESULTS).stream().map(l -> access.toDto(l, query.sellerId())).toList();
    }
}
