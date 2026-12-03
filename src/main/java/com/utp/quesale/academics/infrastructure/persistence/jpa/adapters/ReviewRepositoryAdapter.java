package com.utp.quesale.academics.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.academics.domain.aggregates.ProfessorReview;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ReviewRepository;
import com.utp.quesale.academics.domain.valueobjects.ContentStatus;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.CourseJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ProfessorJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.entities.ReviewJpaEntity;
import com.utp.quesale.academics.infrastructure.persistence.jpa.repositories.ReviewJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ReviewRepositoryAdapter implements ReviewRepository {
    private final ReviewJpaRepository repository;
    private final EntityManager entityManager;

    public ReviewRepositoryAdapter(ReviewJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public ProfessorReview save(ProfessorReview review) {
        ReviewJpaEntity entity = new ReviewJpaEntity();
        entity.setId(review.getId());
        entity.setProfessor(entityManager.getReference(ProfessorJpaEntity.class, review.getProfessorId()));
        entity.setCourse(review.getCourseId() == null ? null : entityManager.getReference(CourseJpaEntity.class, review.getCourseId()));
        entity.setAuthor(entityManager.getReference(StudentJpaEntity.class, review.getAuthorId()));
        entity.setRating(review.getRating());
        entity.setDifficulty(review.getDifficulty());
        entity.setText(review.getText());
        entity.setStatus(review.getStatus());
        entity.setCreatedAt(review.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfessorReview> findById(Long id) {
        return repository.findById(id).map(ReviewRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByAuthor(Long professorId, Long authorId) {
        return repository.existsByProfessor_IdAndAuthor_Id(professorId, authorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfessorReview> findActiveByProfessor(Long professorId, int limit) {
        return repository.findByProfessor_IdAndStatusOrderByCreatedAtDesc(professorId, ContentStatus.ACTIVE, PageRequest.of(0, limit))
                .stream().map(ReviewRepositoryAdapter::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfessorReview> findActiveByUniversity(Long universityId, int limit) {
        return repository.findByProfessor_University_IdAndStatusOrderByCreatedAtDesc(universityId, ContentStatus.ACTIVE, PageRequest.of(0, limit))
                .stream().map(ReviewRepositoryAdapter::toDomain).toList();
    }

    private static ProfessorReview toDomain(ReviewJpaEntity entity) {
        return new ProfessorReview(entity.getId(), entity.getProfessor().getId(),
                entity.getCourse() == null ? null : entity.getCourse().getId(), entity.getAuthor().getId(), entity.getRating(),
                entity.getDifficulty(), entity.getText(), entity.getStatus(), entity.getCreatedAt());
    }
}
