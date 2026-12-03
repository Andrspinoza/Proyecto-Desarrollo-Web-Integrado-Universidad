package com.utp.quesale.suggestions.domain.repositories;

import com.utp.quesale.suggestions.domain.aggregates.Suggestion;

import java.time.Instant;
import java.util.Optional;

public interface SuggestionRepository {
    Suggestion save(Suggestion suggestion);

    Optional<Suggestion> findById(Long id);

    long countByAuthorSince(Long authorId, Instant since);
}
