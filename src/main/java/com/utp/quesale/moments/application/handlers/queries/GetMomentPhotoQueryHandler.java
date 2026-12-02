package com.utp.quesale.moments.application.handlers.queries;

import com.utp.quesale.moments.application.queries.GetMomentPhotoQuery;
import com.utp.quesale.moments.application.services.MomentVisibility;
import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.exceptions.MomentNotFoundException;
import com.utp.quesale.moments.domain.repositories.MomentPhotoRepository;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetMomentPhotoQueryHandler {
    private final MomentVisibility visibility;
    private final MomentPhotoRepository photos;

    public GetMomentPhotoQueryHandler(MomentVisibility visibility, MomentPhotoRepository photos) {
        this.visibility = visibility;
        this.photos = photos;
    }

    @Transactional(readOnly = true)
    public MomentPhoto handle(GetMomentPhotoQuery query) {
        Moment moment = visibility.visibleTo(query.momentId(), query.viewerId());
        if (!moment.hasPhoto()) throw new MomentNotFoundException(query.momentId());
        return photos.findByMomentId(moment.getId()).orElseThrow(() -> new MomentNotFoundException(query.momentId()));
    }
}
