package com.utp.quesale.suggestions.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.suggestions.infrastructure.persistence.jpa.entities.SuggestionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface SuggestionJpaRepository extends JpaRepository<SuggestionJpaEntity, Long> {
    long countByAuthor_IdAndCreatedAtAfter(Long authorId, Instant since);
}
