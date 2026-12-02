package com.utp.quesale.confessions.domain.repositories;

import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ReplyRepository {
    ConfessionReply save(ConfessionReply reply);

    Optional<ConfessionReply> findById(Long id);

    List<ConfessionReply> findActiveByConfession(Long confessionId, int limit);

    Map<Long, Long> countActiveByConfessions(Collection<Long> confessionIds);
}
