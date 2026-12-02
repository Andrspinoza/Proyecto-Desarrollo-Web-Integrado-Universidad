package com.utp.quesale.confessions.domain.repositories;

import com.utp.quesale.confessions.domain.aggregates.Confession;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ConfessionRepository {
    Confession save(Confession confession);

    Optional<Confession> findById(Long id);

    List<Confession> findActive(Long universityId, int limit);

    long countByAuthorSince(Long authorId, Instant since);
}
