package com.utp.quesale.suggestions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import com.utp.quesale.suggestions.domain.repositories.SuggestionRepository;
import com.utp.quesale.suggestions.infrastructure.persistence.jpa.entities.SuggestionJpaEntity;
import com.utp.quesale.suggestions.infrastructure.persistence.jpa.repositories.SuggestionJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@Transactional
public class SuggestionRepositoryAdapter implements SuggestionRepository {
    private final SuggestionJpaRepository repository;
    private final EntityManager entityManager;

    public SuggestionRepositoryAdapter(SuggestionJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public Suggestion save(Suggestion suggestion) {
        SuggestionJpaEntity entity = new SuggestionJpaEntity();
        entity.setId(suggestion.getId());
        entity.setAuthor(suggestion.getAuthorId() == null ? null : entityManager.getReference(StudentJpaEntity.class, suggestion.getAuthorId()));
        entity.setText(suggestion.getText());
        entity.setCreatedAt(suggestion.getCreatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Suggestion> findById(Long id) {
        return repository.findById(id).map(SuggestionRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByAuthorSince(Long authorId, Instant since) {
        return repository.countByAuthor_IdAndCreatedAtAfter(authorId, since);
    }

    private static Suggestion toDomain(SuggestionJpaEntity entity) {
        return new Suggestion(entity.getId(), entity.getAuthor() == null ? null : entity.getAuthor().getId(), entity.getText(),
                entity.getCreatedAt());
    }
}
