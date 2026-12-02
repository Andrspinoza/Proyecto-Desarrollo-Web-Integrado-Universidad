package com.utp.quesale.moments.application.handlers.queries;

import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.moments.application.dtos.MomentViewersDto;
import com.utp.quesale.moments.application.queries.GetMomentViewersQuery;
import com.utp.quesale.moments.application.services.MomentVisibility;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.aggregates.MomentView;
import com.utp.quesale.moments.domain.exceptions.MomentNotYoursException;
import com.utp.quesale.moments.domain.repositories.MomentViewRepository;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetMomentViewersQueryHandler {
    private final MomentVisibility visibility;
    private final MomentViewRepository views;
    private final ModerationContextFacade moderation;
    private final ProfilesContextFacade profiles;

    public GetMomentViewersQueryHandler(MomentVisibility visibility, MomentViewRepository views,
                                        ModerationContextFacade moderation, ProfilesContextFacade profiles) {
        this.visibility = visibility;
        this.views = views;
        this.moderation = moderation;
        this.profiles = profiles;
    }

    @Transactional(readOnly = true)
    public MomentViewersDto handle(GetMomentViewersQuery query) {
        Moment moment = visibility.visibleTo(query.momentId(), query.ownerId());
        if (!moment.isAuthoredBy(query.ownerId())) throw new MomentNotYoursException(query.momentId());
        List<MomentView> seen = views.findByMomentId(moment.getId()).stream()
                .filter(view -> !moderation.isBlocked(query.ownerId(), view.getViewerId()))
                .toList();
        int total = seen.stream().mapToInt(MomentView::getTimes).sum();
        List<MomentViewersDto.Viewer> viewers = seen.stream()
                .map(view -> new MomentViewersDto.Viewer(view.getViewerId(),
                        profiles.firstNameOfStudent(view.getViewerId()).orElse(""),
                        profiles.photoKeyOfStudent(view.getViewerId()).orElse(null),
                        view.getTimes(), view.getLastViewedAt()))
                .toList();
        return new MomentViewersDto(seen.size(), total, viewers);
    }
}
