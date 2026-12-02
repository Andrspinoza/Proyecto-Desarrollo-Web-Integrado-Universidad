package com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.repositories.ReplyRepository;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ConfessionJpaEntity;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ConfessionReplyJpaEntity;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories.ConfessionReplyJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
@Transactional
public class ReplyRepositoryAdapter implements ReplyRepository {
    private final ConfessionReplyJpaRepository repository;
    private final EntityManager entityManager;

    public ReplyRepositoryAdapter(ConfessionReplyJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ConfessionReply save(ConfessionReply reply) {
        ConfessionReplyJpaEntity entity = new ConfessionReplyJpaEntity();
        entity.setId(reply.getId());
        entity.setConfession(entityManager.getReference(ConfessionJpaEntity.class, reply.getConfessionId()));
        entity.setAuthor(entityManager.getReference(StudentJpaEntity.class, reply.getAuthorId()));
        entity.setText(reply.getText());
        entity.setRevealed(reply.isRevealed());
        entity.setStatus(reply.getStatus());
        entity.setCreatedAt(reply.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConfessionReply> findById(Long id) {
        return repository.findById(id).map(ReplyRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConfessionReply> findActiveByConfession(Long confessionId, int limit) {
        return repository.findByConfession(confessionId, ContentStatus.ACTIVE, PageRequest.of(0, limit)).stream()
                .map(ReplyRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> countActiveByConfessions(Collection<Long> confessionIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (confessionIds.isEmpty()) return counts;
        for (Object[] row : repository.countByConfessions(confessionIds, ContentStatus.ACTIVE)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    private static ConfessionReply toDomain(ConfessionReplyJpaEntity entity) {
        return new ConfessionReply(entity.getId(), entity.getConfession().getId(), entity.getAuthor().getId(),
                entity.getText(), entity.isRevealed(), entity.getStatus(), entity.getCreatedAt());
    }
}
