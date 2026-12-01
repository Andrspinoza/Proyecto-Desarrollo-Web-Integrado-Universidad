package com.utp.quesale.profiles.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.profiles.domain.aggregates.ProfileVisit;
import com.utp.quesale.profiles.domain.repositories.ProfileVisitRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.ProfileVisitJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.repositories.ProfileVisitJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ProfileVisitRepositoryAdapter implements ProfileVisitRepository {
    private final ProfileVisitJpaRepository repository;
    private final EntityManager entityManager;

    public ProfileVisitRepositoryAdapter(ProfileVisitJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ProfileVisit save(ProfileVisit visit) {
        ProfileVisitJpaEntity entity = new ProfileVisitJpaEntity();
        entity.setId(visit.getId());
        entity.setViewer(entityManager.getReference(StudentJpaEntity.class, visit.getViewerId()));
        entity.setViewed(entityManager.getReference(StudentJpaEntity.class, visit.getViewedId()));
        entity.setTimes(visit.getTimes());
        entity.setLastViewedAt(visit.getLastViewedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileVisit> find(Long viewerId, Long viewedId) {
        return repository.findByViewer_IdAndViewed_Id(viewerId, viewedId).map(ProfileVisitRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileVisit> findByViewedId(Long viewedId) {
        return repository.findByViewed_IdOrderByLastViewedAtDesc(viewedId).stream()
                .map(ProfileVisitRepositoryAdapter::toDomain)
                .toList();
    }

    private static ProfileVisit toDomain(ProfileVisitJpaEntity entity) {
        return new ProfileVisit(entity.getId(), entity.getViewer().getId(), entity.getViewed().getId(),
                entity.getTimes(), entity.getLastViewedAt());
    }
}
