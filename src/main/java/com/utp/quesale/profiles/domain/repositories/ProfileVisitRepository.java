package com.utp.quesale.profiles.domain.repositories;

import com.utp.quesale.profiles.domain.aggregates.ProfileVisit;

import java.util.List;
import java.util.Optional;

public interface ProfileVisitRepository {
    ProfileVisit save(ProfileVisit visit);

    Optional<ProfileVisit> find(Long viewerId, Long viewedId);

    List<ProfileVisit> findByViewedId(Long viewedId);
}
