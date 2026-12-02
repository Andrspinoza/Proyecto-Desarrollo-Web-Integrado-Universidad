package com.utp.quesale.moments.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.moments.domain.aggregates.Moment;
import com.utp.quesale.moments.domain.repositories.MomentRepository;
import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentJpaEntity;
import com.utp.quesale.moments.infrastructure.persistence.jpa.repositories.MomentJpaRepository;
import com.utp.quesale.moments.infrastructure.persistence.jpa.repositories.MomentPhotoJpaRepository;
import com.utp.quesale.moments.infrastructure.persistence.jpa.repositories.MomentViewJpaRepository;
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
public class MomentRepositoryAdapter implements MomentRepository {
    private final MomentJpaRepository repository;
    private final MomentPhotoJpaRepository photos;
    private final MomentViewJpaRepository views;
    private final EntityManager entityManager;

    public MomentRepositoryAdapter(MomentJpaRepository repository, MomentPhotoJpaRepository photos,
                                   MomentViewJpaRepository views, EntityManager entityManager) {
        this.repository = repository;
        this.photos = photos;
        this.views = views;
        this.entityManager = entityManager;
    }

    @Override
    public Moment save(Moment moment) {
        MomentJpaEntity entity = new MomentJpaEntity();
        entity.setId(moment.getId());
        entity.setAuthor(entityManager.getReference(StudentJpaEntity.class, moment.getAuthorId()));
        entity.setText(moment.getText());
        entity.setWithPhoto(moment.hasPhoto());
        entity.setCreatedAt(moment.getCreatedAt());
        entity.setExpiresAt(moment.getExpiresAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Moment> findById(Long id) {
        return repository.findById(id).map(MomentRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Moment> findActive(Instant now, int limit) {
        return repository.findActive(now, PageRequest.of(0, limit)).stream()
                .map(MomentRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveByAuthor(Long authorId, Instant now) {
        return repository.countByAuthor_IdAndExpiresAtAfter(authorId, now);
    }

    @Override
    public void delete(Long momentId) {
        removeAll(List.of(momentId));
    }

    @Override
    public int deleteExpired(Instant now) {
        List<Long> expired = repository.findExpiredIds(now);
        if (!expired.isEmpty()) removeAll(expired);
        return expired.size();
    }

    private void removeAll(List<Long> ids) {
        views.deleteByMomentIds(ids);
        photos.deleteAllByIdInBatch(ids);
        repository.deleteAllByIdInBatch(ids);
    }

    private static Moment toDomain(MomentJpaEntity entity) {
        return new Moment(entity.getId(), entity.getAuthor().getId(), entity.getText(), entity.isWithPhoto(),
                entity.getCreatedAt(), entity.getExpiresAt());
    }
}
