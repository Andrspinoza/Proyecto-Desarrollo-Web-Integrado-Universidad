package com.utp.quesale.confessions.application.services;

import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotFoundException;
import com.utp.quesale.confessions.domain.repositories.ConfessionRepository;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;

@Service
public class ConfessionAccess {
    private final ConfessionRepository confessions;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;
    private final FeatureFlags features;

    public ConfessionAccess(ConfessionRepository confessions, ModerationContextFacade moderation,
                            ProfilesContextFacade profiles, FeatureFlags features) {
        this.confessions = confessions;
        this.moderation = moderation;
        this.profiles = profiles;
        this.features = features;
    }

    public Confession visibleTo(Long confessionId, Long viewerId) {
        features.require(Feature.CONFESSIONS);
        Confession confession = confessions.findById(confessionId).orElseThrow(() -> new ConfessionNotFoundException(confessionId));
        if (!confession.isActive()) throw new ConfessionNotFoundException(confessionId);
        if (confession.isWrittenBy(viewerId)) return confession;
        boolean sameUniversity = profiles.universityOfStudent(viewerId).map(confession.getUniversityId()::equals).orElse(false);
        if (!sameUniversity || moderation.isBlocked(viewerId, confession.getAuthorId()))
            throw new ConfessionNotFoundException(confessionId);
        return confession;
    }
}
