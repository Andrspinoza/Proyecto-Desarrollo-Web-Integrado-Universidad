package com.utp.quesale.suggestions.infrastructure;

import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import com.utp.quesale.suggestions.infrastructure.persistence.jpa.adapters.SuggestionRepositoryAdapter;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(SuggestionRepositoryAdapter.class)
class SuggestionRepositoryAdapterTest {
    @Autowired
    SuggestionRepositoryAdapter suggestions;
    @Autowired
    EntityManager entityManager;

    @Test
    @DisplayName("Guarda una sugerencia sin autor y cuenta 0 para quien no envió")
    void savesAnonymous() {
        Suggestion saved = suggestions.save(Suggestion.send(null, "Agreguen un modo para estudiar juntos", Instant.parse("2026-12-03T18:00:00Z")));
        entityManager.flush();
        entityManager.clear();

        Suggestion found = suggestions.findById(saved.getId()).orElseThrow();
        assertNull(found.getAuthorId());
        assertEquals("Agreguen un modo para estudiar juntos", found.getText());
        assertEquals(0, suggestions.countByAuthorSince(99L, Instant.parse("2026-12-01T00:00:00Z")));
    }
}
