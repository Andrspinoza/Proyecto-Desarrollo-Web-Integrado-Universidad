package com.utp.quesale.academics.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.CourseRepository;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.CourseJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.repositories.CourseJpaRepository;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class CourseRepositoryAdapter implements CourseRepository {
    private final CourseJpaRepository repository;
    private final EntityManager entityManager;

    public CourseRepositoryAdapter(CourseJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public CatalogEntry save(CatalogEntry course) {
        CourseJpaEntity entity = new CourseJpaEntity();
        entity.setId(course.getId());
        entity.setUniversity(entityManager.getReference(UniversityJpaEntity.class, course.getUniversityId()));
        entity.setName(course.getName());
        entity.setNormalizedName(course.getNormalizedName());
        entity.setCreatedAt(course.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CatalogEntry> findById(Long id) {
        return repository.findById(id).map(CourseRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CatalogEntry> findByName(Long universityId, String normalizedName) {
        return repository.findByUniversity_IdAndNormalizedName(universityId, normalizedName).map(CourseRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CatalogEntry> search(Long universityId, String normalizedText, int limit) {
        return repository.findByUniversity_IdAndNormalizedNameContainingOrderByNameAsc(universityId, normalizedText, PageRequest.of(0, limit))
                .stream().map(CourseRepositoryAdapter::toDomain).toList();
    }

    private static CatalogEntry toDomain(CourseJpaEntity entity) {
        return new CatalogEntry(entity.getId(), entity.getUniversity().getId(), entity.getName(), entity.getCreatedAt());
    }
}
