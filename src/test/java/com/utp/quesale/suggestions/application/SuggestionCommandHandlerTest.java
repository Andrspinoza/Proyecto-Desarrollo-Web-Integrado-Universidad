package com.utp.quesale.suggestions.application;

import com.utp.quesale.suggestions.application.commands.SendSuggestionCommand;
import com.utp.quesale.suggestions.application.handlers.SuggestionCommandHandler;
import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import com.utp.quesale.suggestions.domain.exceptions.DailySuggestionLimitException;
import com.utp.quesale.suggestions.domain.repositories.SuggestionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class SuggestionCommandHandlerTest {
    private static final Instant NOW = Instant.parse("2026-12-03T18:00:00Z");
    private final List<Suggestion> store = new ArrayList<>();
    private final List<Long> notified = new ArrayList<>();
    private final SuggestionRepository repository = new SuggestionRepository() {
        public Suggestion save(Suggestion s) {
            Suggestion saved = new Suggestion((long) store.size() + 1, s.getAuthorId(), s.getText(), s.getCreatedAt());
            store.add(saved);
            return saved;
        }
        public Optional<Suggestion> findById(Long id) { return store.stream().filter(s -> s.getId().equals(id)).findFirst(); }
        public long countByAuthorSince(Long author, Instant since) {
            return store.stream().filter(s -> author.equals(s.getAuthorId()) && s.getCreatedAt().isAfter(since)).count();
        }
    };
    private final SuggestionCommandHandler handler = new SuggestionCommandHandler(repository, s -> notified.add(s.getId()),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    @DisplayName("Guarda la sugerencia y avisa al equipo; con sesión, hasta 5 por día")
    void sendsWithDailyLimit() {
        for (int i = 0; i < SuggestionCommandHandler.DAILY_LIMIT; i++) handler.handle(new SendSuggestionCommand(1L, "Idea número " + i));
        assertThrows(DailySuggestionLimitException.class, () -> handler.handle(new SendSuggestionCommand(1L, "Una más")));
        assertEquals(6L, handler.handle(new SendSuggestionCommand(2L, "Otra persona sí puede")));
        assertEquals(6, notified.size());
    }

    @Test
    @DisplayName("Sin sesión se guarda sin autor, y si el correo falla igual queda guardada")
    void anonymousAndMailFailure() {
        SuggestionCommandHandler failing = new SuggestionCommandHandler(repository, s -> { throw new IllegalStateException("smtp"); },
                Clock.fixed(NOW, ZoneOffset.UTC));
        Long id = failing.handle(new SendSuggestionCommand(null, "Pongan más juegos"));
        assertNull(repository.findById(id).orElseThrow().getAuthorId());
    }
}
