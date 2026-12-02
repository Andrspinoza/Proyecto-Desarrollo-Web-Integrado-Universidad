package com.utp.quesale.academics.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ProfessorRepository;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ProfessorJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.repositories.ProfessorJpaRepository;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ProfessorRepositoryAdapter implements ProfessorRepository {
    private final ProfessorJpaRepository repository;
    private final EntityManager entityManager;

    public ProfessorRepositoryAdapter(ProfessorJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public CatalogEntry save(CatalogEntry professor) {
        ProfessorJpaEntity entity = new ProfessorJpaEntity();
        entity.setId(professor.getId());
        entity.setUniversity(entityManager.getReference(UniversityJpaEntity.class, professor.getUniversityId()));
        entity.setName(professor.getName());
        entity.setNormalizedName(professor.getNormalizedName());
        entity.setCreatedAt(professor.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CatalogEntry> findById(Long id) {
        return repository.findById(id).map(ProfessorRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CatalogEntry> findByName(Long universityId, String normalizedName) {
        return repository.findByUniversity_IdAndNormalizedName(universityId, normalizedName).map(ProfessorRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CatalogEntry> search(Long universityId, String normalizedText, int limit) {
        return repository.findByUniversity_IdAndNormalizedNameContainingOrderByNameAsc(universityId, normalizedText, PageRequest.of(0, limit))
                .stream().map(ProfessorRepositoryAdapter::toDomain).toList();
    }

    private static CatalogEntry toDomain(ProfessorJpaEntity entity) {
        return new CatalogEntry(entity.getId(), entity.getUniversity().getId(), entity.getName(), entity.getCreatedAt());
    }
}
