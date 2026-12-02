package com.utp.quesale.moments.application.services;

import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.exceptions.MomentNotFoundException;
import com.utp.quesale.moments.domain.repositories.MomentRepository;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
public class MomentVisibility {
    private final MomentRepository moments;
    private final ModerationContextFacade moderation;
    private final FeatureFlags features;
    private final Clock clock;

    public MomentVisibility(MomentRepository moments, ModerationContextFacade moderation, FeatureFlags features,
                            Clock clock) {
        this.moments = moments;
        this.moderation = moderation;
        this.features = features;
        this.clock = clock;
    }

    public Moment visibleTo(Long momentId, Long viewerId) {
        features.require(Feature.MOMENTS);
        Moment moment = moments.findById(momentId).orElseThrow(() -> new MomentNotFoundException(momentId));
        if (!moment.isActiveAt(clock.instant())) throw new MomentNotFoundException(momentId);
        if (!moment.isAuthoredBy(viewerId) && moderation.isBlocked(viewerId, moment.getAuthorId()))
            throw new MomentNotFoundException(momentId);
        return moment;
    }
}
