package com.utp.quesale.moments.domain.repositories;

import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;

import java.util.Optional;

public interface MomentPhotoRepository {
    void save(Long momentId, MomentPhoto photo);

    Optional<MomentPhoto> findByMomentId(Long momentId);
}
