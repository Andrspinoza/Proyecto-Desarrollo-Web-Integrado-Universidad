package com.utp.quesale.chatextras.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities.ChatReactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ChatReactionJpaRepository extends JpaRepository<ChatReactionJpaEntity, Long> {
    Optional<ChatReactionJpaEntity> findByTargetAndTargetIdAndReactor_Id(ReactionTarget target, Long targetId, Long reactorId);

    List<ChatReactionJpaEntity> findByTargetAndTargetIdIn(ReactionTarget target, Collection<Long> targetIds);
}
