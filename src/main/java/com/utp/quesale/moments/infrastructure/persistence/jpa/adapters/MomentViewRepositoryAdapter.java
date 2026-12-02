package com.utp.quesale.moments.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.moments.domain.aggregates.MomentView;
import com.utp.quesale.moments.domain.repositories.MomentViewRepository;
import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentJpaEntity;
import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentViewJpaEntity;
import com.utp.quesale.moments.infrastructure.persistence.jpa.repositories.MomentViewJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@Transactional
public class MomentViewRepositoryAdapter implements MomentViewRepository {
    private final MomentViewJpaRepository repository;
    private final EntityManager entityManager;

    public MomentViewRepositoryAdapter(MomentViewJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public MomentView save(MomentView view) {
        MomentViewJpaEntity entity = new MomentViewJpaEntity();
        entity.setId(view.getId());
        entity.setMoment(entityManager.getReference(MomentJpaEntity.class, view.getMomentId()));
        entity.setViewer(entityManager.getReference(StudentJpaEntity.class, view.getViewerId()));
        entity.setTimes(view.getTimes());
        entity.setLastViewedAt(view.getLastViewedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MomentView> find(Long momentId, Long viewerId) {
        return repository.findByMoment_IdAndViewer_Id(momentId, viewerId).map(MomentViewRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MomentView> findByMomentId(Long momentId) {
        return repository.findByMomentId(momentId).stream().map(MomentViewRepositoryAdapter::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> momentIdsViewedBy(Long viewerId, Collection<Long> momentIds) {
        if (momentIds.isEmpty()) return Set.of();
        return new HashSet<>(repository.findViewedMomentIds(viewerId, momentIds));
    }

    private static MomentView toDomain(MomentViewJpaEntity entity) {
        return new MomentView(entity.getId(), entity.getMoment().getId(), entity.getViewer().getId(),
                entity.getTimes(), entity.getLastViewedAt());
    }
}
