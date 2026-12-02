package com.utp.quesale.chatextras.domain.repositories;

import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReactionRepository {
    ChatReaction save(ChatReaction reaction);

    Optional<ChatReaction> find(ReactionTarget target, Long targetId, Long reactorId);

    void delete(Long reactionId);

    List<ChatReaction> findByTargets(ReactionTarget target, Collection<Long> targetIds);
}
