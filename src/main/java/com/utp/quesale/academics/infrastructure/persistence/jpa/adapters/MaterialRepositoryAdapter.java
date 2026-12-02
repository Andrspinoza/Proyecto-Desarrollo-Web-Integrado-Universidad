package com.utp.quesale.academics.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.academics.domain.aggregates.StudyMaterial;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.MaterialRepository;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.CourseJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.MaterialJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ProfessorJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.repositories.MaterialJpaRepository;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class MaterialRepositoryAdapter implements MaterialRepository {
    private final MaterialJpaRepository repository;
    private final EntityManager entityManager;

    public MaterialRepositoryAdapter(MaterialJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public StudyMaterial save(StudyMaterial material, byte[] file) {
        MaterialJpaEntity entity = new MaterialJpaEntity();
        entity.setUniversity(entityManager.getReference(UniversityJpaEntity.class, material.getUniversityId()));
        entity.setCourse(entityManager.getReference(CourseJpaEntity.class, material.getCourseId()));
        entity.setProfessor(material.getProfessorId() == null ? null : entityManager.getReference(ProfessorJpaEntity.class, material.getProfessorId()));
        entity.setUploader(entityManager.getReference(StudentJpaEntity.class, material.getUploaderId()));
        entity.setKind(material.getKind());
        entity.setTitle(material.getTitle());
        entity.setDescription(material.getDescription());
        entity.setContentType(material.getContentType());
        entity.setData(file);
        entity.setStatus(material.getStatus());
        entity.setCreatedAt(material.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    public StudyMaterial update(StudyMaterial material) {
        MaterialJpaEntity entity = repository.findById(material.getId()).orElseThrow();
        entity.setStatus(material.getStatus());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudyMaterial> findById(Long id) {
        return repository.findById(id).map(MaterialRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<byte[]> fileOf(Long id) {
        return repository.findById(id).map(MaterialJpaEntity::getData);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudyMaterial> findActive(Long universityId, Long courseId, Long professorId, int limit) {
        return repository.findActive(universityId, courseId, professorId, ContentStatus.ACTIVE, PageRequest.of(0, limit)).stream()
                .map(MaterialRepositoryAdapter::toDomain)
                .toList();
    }

    private static StudyMaterial toDomain(MaterialJpaEntity entity) {
        return new StudyMaterial(entity.getId(), entity.getUniversity().getId(), entity.getCourse().getId(),
                entity.getProfessor() == null ? null : entity.getProfessor().getId(), entity.getUploader().getId(),
                entity.getKind(), entity.getTitle(), entity.getDescription(), entity.getContentType(), entity.getStatus(),
                entity.getCreatedAt());
    }
}
