package com.utp.quesale.moments.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.moments.domain.repositories.MomentPhotoRepository;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentJpaEntity;
import com.utp.quesale.moments.infrastructure.persistence.jpa.entities.MomentPhotoJpaEntity;
import com.utp.quesale.moments.infrastructure.persistence.jpa.repositories.MomentPhotoJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class MomentPhotoRepositoryAdapter implements MomentPhotoRepository {
    private final MomentPhotoJpaRepository repository;
    private final EntityManager entityManager;

    public MomentPhotoRepositoryAdapter(MomentPhotoJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public void save(Long momentId, MomentPhoto photo) {
        MomentPhotoJpaEntity entity = new MomentPhotoJpaEntity();
        entity.setMoment(entityManager.getReference(MomentJpaEntity.class, momentId));
        entity.setContentType(photo.contentType());
        entity.setData(photo.data());
        repository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MomentPhoto> findByMomentId(Long momentId) {
        return repository.findById(momentId).map(entity -> new MomentPhoto(entity.getContentType(), entity.getData()));
    }
}
