package com.utp.quesale.moments.domain.repositories;

import com.utp.quesale.moments.domain.aggregates.Moment;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MomentRepository {
    Moment save(Moment moment);

    Optional<Moment> findById(Long id);

    List<Moment> findActive(Instant now, int limit);

    long countActiveByAuthor(Long authorId, Instant now);

    void delete(Long momentId);

    int deleteExpired(Instant now);
}
