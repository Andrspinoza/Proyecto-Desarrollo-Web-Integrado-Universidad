package com.utp.quesale.moments.application.handlers.commands;

import com.utp.quesale.moments.application.commands.DeleteMomentCommand;
import com.utp.quesale.moments.application.commands.PostMomentCommand;
import com.utp.quesale.moments.application.commands.RegisterMomentViewCommand;
import com.utp.quesale.moments.application.services.MomentVisibility;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.aggregates.MomentView;
import com.utp.quesale.moments.domain.exceptions.MomentAuthorNotFoundException;
import com.utp.quesale.moments.domain.exceptions.MomentNotFoundException;
import com.utp.quesale.moments.domain.exceptions.MomentNotYoursException;
import com.utp.quesale.moments.domain.exceptions.TooManyActiveMomentsException;
import com.utp.quesale.moments.domain.repositories.MomentPhotoRepository;
import com.utp.quesale.moments.domain.repositories.MomentRepository;
import com.utp.quesale.moments.domain.repositories.MomentViewRepository;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class MomentCommandHandler {
    public static final int MAX_ACTIVE_PER_AUTHOR = 10;

    private final MomentRepository moments;
    private final MomentPhotoRepository photos;
    private final MomentViewRepository views;
    private final ProfilesContextFacade profiles;
    private final MomentVisibility visibility;
    private final FeatureFlags features;
    private final Clock clock;

    public MomentCommandHandler(MomentRepository moments, MomentPhotoRepository photos, MomentViewRepository views,
                                ProfilesContextFacade profiles, MomentVisibility visibility, FeatureFlags features,
                                Clock clock) {
        this.moments = moments;
        this.photos = photos;
        this.views = views;
        this.profiles = profiles;
        this.visibility = visibility;
        this.features = features;
        this.clock = clock;
    }

    @Transactional
    public Long post(PostMomentCommand command) {
        features.require(Feature.MOMENTS);
        if (!profiles.existsStudent(command.authorId())) throw new MomentAuthorNotFoundException(command.authorId());
        Instant now = clock.instant();
        if (moments.countActiveByAuthor(command.authorId(), now) >= MAX_ACTIVE_PER_AUTHOR)
            throw new TooManyActiveMomentsException(MAX_ACTIVE_PER_AUTHOR);
        boolean withPhoto = command.photo() != null && command.photo().length > 0;
        MomentPhoto photo = withPhoto ? MomentPhoto.of(command.photo()) : null;
        Moment moment = withPhoto
                ? Moment.ofPhoto(command.authorId(), command.text(), now)
                : Moment.ofText(command.authorId(), command.text(), now);
        Moment saved = moments.save(moment);
        if (photo != null) photos.save(saved.getId(), photo);
        return saved.getId();
    }

    @Transactional
    public void delete(DeleteMomentCommand command) {
        features.require(Feature.MOMENTS);
        Moment moment = moments.findById(command.momentId())
                .orElseThrow(() -> new MomentNotFoundException(command.momentId()));
        if (!moment.isAuthoredBy(command.requesterId())) throw new MomentNotYoursException(command.momentId());
        moments.delete(moment.getId());
    }

    @Transactional
    public void registerView(RegisterMomentViewCommand command) {
        Moment moment = visibility.visibleTo(command.momentId(), command.viewerId());
        if (moment.isAuthoredBy(command.viewerId())) return;
        Instant now = clock.instant();
        MomentView view = views.find(moment.getId(), command.viewerId()).orElse(null);
        if (view == null) view = MomentView.first(moment.getId(), command.viewerId(), now);
        else view.viewedAgain(now);
        views.save(view);
    }
}
