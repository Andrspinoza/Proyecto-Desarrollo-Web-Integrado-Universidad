package com.utp.quesale.moments.application.handlers.queries;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.moments.application.dtos.MomentDto;
import com.utp.quesale.moments.application.queries.GetMomentFeedQuery;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.repositories.MomentRepository;
import com.utp.quesale.moments.domain.repositories.MomentViewRepository;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GetMomentFeedQueryHandler {
    public static final int CANDIDATES = 300;
    public static final int FEED_SIZE = 100;

    private final MomentRepository moments;
    private final MomentViewRepository views;
    private final ConnectionsContextFacade connections;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;
    private final FeatureFlags features;
    private final Clock clock;

    public GetMomentFeedQueryHandler(MomentRepository moments, MomentViewRepository views,
                                     ConnectionsContextFacade connections, ModerationContextFacade moderation,
                                     ProfilesContextFacade profiles, FeatureFlags features, Clock clock) {
        this.moments = moments;
        this.views = views;
        this.connections = connections;
        this.moderation = moderation;
        this.profiles = profiles;
        this.features = features;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<MomentDto> handle(GetMomentFeedQuery query) {
        features.require(Feature.MOMENTS);
        Long viewerId = query.viewerId();
        Map<Long, Boolean> blocked = new HashMap<>();
        Map<Long, Boolean> connected = new HashMap<>();
        List<Moment> visible = moments.findActive(clock.instant(), CANDIDATES).stream()
                .filter(moment -> moment.isAuthoredBy(viewerId) || !blocked.computeIfAbsent(moment.getAuthorId(),
                        author -> moderation.isBlocked(viewerId, author)))
                .toList();
        Set<Long> seen = views.momentIdsViewedBy(viewerId, visible.stream().map(Moment::getId).toList());
        Comparator<MomentDto> order = Comparator.comparing((MomentDto dto) -> !dto.mine())
                .thenComparing(dto -> !dto.fromConnection());
        return visible.stream()
                .map(moment -> toDto(moment, viewerId, seen, connected))
                .sorted(order)
                .limit(FEED_SIZE)
                .toList();
    }

    private MomentDto toDto(Moment moment, Long viewerId, Set<Long> seen, Map<Long, Boolean> connected) {
        boolean mine = moment.isAuthoredBy(viewerId);
        boolean fromConnection = !mine && connected.computeIfAbsent(moment.getAuthorId(),
                author -> connections.areConnected(viewerId, author));
        return new MomentDto(moment.getId(), moment.getAuthorId(),
                profiles.firstNameOfStudent(moment.getAuthorId()).orElse(""),
                profiles.photoKeyOfStudent(moment.getAuthorId()).orElse(null),
                moment.getText(), moment.hasPhoto(), moment.getCreatedAt(), moment.getExpiresAt(),
                mine, fromConnection, mine || seen.contains(moment.getId()));
    }
}
