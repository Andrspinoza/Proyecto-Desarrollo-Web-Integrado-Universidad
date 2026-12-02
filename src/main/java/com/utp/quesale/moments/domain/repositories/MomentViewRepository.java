package com.utp.quesale.moments.domain.repositories;

import com.utp.quesale.moments.domain.aggregates.MomentView;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MomentViewRepository {
    MomentView save(MomentView view);

    Optional<MomentView> find(Long momentId, Long viewerId);

    List<MomentView> findByMomentId(Long momentId);

    Set<Long> momentIdsViewedBy(Long viewerId, Collection<Long> momentIds);
}
