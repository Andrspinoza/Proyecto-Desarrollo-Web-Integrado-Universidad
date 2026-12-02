package com.utp.quesale.confessions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.repositories.ConfessionRepository;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.entities.ConfessionJpaEntity;
import com.utp.quesale.confessions.infrastructure.persistence.jpa.repositories.ConfessionJpaRepository;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ConfessionRepositoryAdapter implements ConfessionRepository {
    private final ConfessionJpaRepository repository;
    private final EntityManager entityManager;

    public ConfessionRepositoryAdapter(ConfessionJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public Confession save(Confession confession) {
        ConfessionJpaEntity entity = new ConfessionJpaEntity();
        entity.setId(confession.getId());
        entity.setUniversity(entityManager.getReference(UniversityJpaEntity.class, confession.getUniversityId()));
        entity.setAuthor(entityManager.getReference(StudentJpaEntity.class, confession.getAuthorId()));
        entity.setText(confession.getText());
        entity.setStatus(confession.getStatus());
        entity.setCreatedAt(confession.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Confession> findById(Long id) {
        return repository.findById(id).map(ConfessionRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Confession> findActive(Long universityId, int limit) {
        return repository.findByUniversity(universityId, ContentStatus.ACTIVE, PageRequest.of(0, limit)).stream()
                .map(ConfessionRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAuthorSince(Long authorId, Instant since) {
        return repository.countByAuthor_IdAndCreatedAtAfter(authorId, since);
    }

    private static Confession toDomain(ConfessionJpaEntity entity) {
        return new Confession(entity.getId(), entity.getUniversity().getId(), entity.getAuthor().getId(), entity.getText(),
                entity.getStatus(), entity.getCreatedAt());
    }
}
