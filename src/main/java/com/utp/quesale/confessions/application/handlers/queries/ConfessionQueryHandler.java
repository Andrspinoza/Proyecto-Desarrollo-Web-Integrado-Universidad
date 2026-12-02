package com.utp.quesale.confessions.application.handlers.queries;

import com.utp.quesale.confessions.application.dtos.ConfessionDetailDto;
import com.utp.quesale.confessions.application.dtos.ConfessionDto;
import com.utp.quesale.confessions.application.dtos.ReplyDto;
import com.utp.quesale.confessions.application.queries.GetConfessionFeedQuery;
import com.utp.quesale.confessions.application.queries.GetConfessionQuery;
import com.utp.quesale.confessions.application.services.ConfessionAccess;
import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.repositories.ConfessionRepository;
import com.utp.quesale.confessions.domain.repositories.ReplyRepository;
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
public class ConfessionQueryHandler {
    public static final int FEED_SIZE = 50;
    public static final int REPLIES = 100;

    private final ConfessionRepository confessions;
    private final ReplyRepository replies;
    private final ConfessionAccess access;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;
    private final FeatureFlags features;

    public ConfessionQueryHandler(ConfessionRepository confessions, ReplyRepository replies, ConfessionAccess access,
                                  ModerationContextFacade moderation, ProfilesContextFacade profiles, FeatureFlags features) {
        this.confessions = confessions;
        this.replies = replies;
        this.access = access;
        this.moderation = moderation;
        this.profiles = profiles;
        this.features = features;
    }

    @Transactional(readOnly = true)
    public List<ConfessionDto> handle(GetConfessionFeedQuery query) {
        features.require(Feature.CONFESSIONS);
        Long universityId = profiles.universityOfStudent(query.viewerId()).orElse(null);
        if (universityId == null) return List.of();
        Map<Long, Boolean> blocked = new HashMap<>();
        List<Confession> visible = confessions.findActive(universityId, FEED_SIZE * 2).stream()
                .filter(c -> c.isWrittenBy(query.viewerId()) || !blocked.computeIfAbsent(c.getAuthorId(),
                        author -> moderation.isBlocked(query.viewerId(), author)))
                .limit(FEED_SIZE)
                .toList();
        Map<Long, Long> counts = replies.countActiveByConfessions(visible.stream().map(Confession::getId).toList());
        return visible.stream().map(c -> toDto(c, query.viewerId(), counts.getOrDefault(c.getId(), 0L))).toList();
    }

    @Transactional(readOnly = true)
    public ConfessionDetailDto handle(GetConfessionQuery query) {
        Confession confession = access.visibleTo(query.confessionId(), query.viewerId());
        List<ConfessionReply> list = replies.findActiveByConfession(confession.getId(), REPLIES);
        List<ReplyDto> dtos = list.stream()
                .filter(r -> r.isWrittenBy(query.viewerId()) || !moderation.isBlocked(query.viewerId(), r.getAuthorId()))
                .map(r -> new ReplyDto(r.getId(), r.getText(), r.getCreatedAt(),
                        r.isRevealed() ? profiles.firstNameOfStudent(r.getAuthorId()).orElse(null) : null,
                        r.isWrittenBy(query.viewerId())))
                .toList();
        return new ConfessionDetailDto(toDto(confession, query.viewerId(), dtos.size()), dtos);
    }

    private static ConfessionDto toDto(Confession c, Long viewerId, long replyCount) {
        return new ConfessionDto(c.getId(), c.getText(), c.getCreatedAt(), replyCount, c.isWrittenBy(viewerId));
    }
}
