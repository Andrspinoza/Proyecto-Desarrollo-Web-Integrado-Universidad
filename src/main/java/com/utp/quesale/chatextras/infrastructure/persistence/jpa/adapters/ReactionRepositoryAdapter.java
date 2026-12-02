package com.utp.quesale.chatextras.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.repositories.ReactionRepository;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.entities.ChatReactionJpaEntity;
import com.utp.quesale.chatextras.infrastructure.persistence.jpa.repositories.ChatReactionJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ReactionRepositoryAdapter implements ReactionRepository {
    private final ChatReactionJpaRepository repository;
    private final EntityManager entityManager;

    public ReactionRepositoryAdapter(ChatReactionJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ChatReaction save(ChatReaction reaction) {
        ChatReactionJpaEntity entity = new ChatReactionJpaEntity();
        entity.setId(reaction.getId());
        entity.setTarget(reaction.getTarget());
        entity.setTargetId(reaction.getTargetId());
        entity.setReactor(entityManager.getReference(StudentJpaEntity.class, reaction.getReactorId()));
        entity.setEmoji(reaction.getEmoji());
        entity.setCreatedAt(reaction.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChatReaction> find(ReactionTarget target, Long targetId, Long reactorId) {
        return repository.findByTargetAndTargetIdAndReactor_Id(target, targetId, reactorId).map(ReactionRepositoryAdapter::toDomain);
    }

    @Override
    public void delete(Long reactionId) {
        repository.deleteById(reactionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatReaction> findByTargets(ReactionTarget target, Collection<Long> targetIds) {
        if (targetIds.isEmpty()) return List.of();
        return repository.findByTargetAndTargetIdIn(target, targetIds).stream().map(ReactionRepositoryAdapter::toDomain).toList();
    }

    private static ChatReaction toDomain(ChatReactionJpaEntity entity) {
        return new ChatReaction(entity.getId(), entity.getTarget(), entity.getTargetId(), entity.getReactor().getId(),
                entity.getEmoji(), entity.getCreatedAt());
    }
}
