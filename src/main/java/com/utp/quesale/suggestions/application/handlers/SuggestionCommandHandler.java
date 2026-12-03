package com.utp.quesale.suggestions.application.handlers;

import com.utp.quesale.suggestions.application.commands.SendSuggestionCommand;
import com.utp.quesale.suggestions.domain.aggregates.Suggestion;
import com.utp.quesale.suggestions.domain.exceptions.DailySuggestionLimitException;
import com.utp.quesale.suggestions.domain.repositories.SuggestionRepository;
import com.utp.quesale.suggestions.domain.services.SuggestionNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class SuggestionCommandHandler {
    public static final int DAILY_LIMIT = 5;
    private static final Logger log = LoggerFactory.getLogger(SuggestionCommandHandler.class);

    private final SuggestionRepository suggestions;
    private final SuggestionNotifier notifier;
    private final Clock clock;

    public SuggestionCommandHandler(SuggestionRepository suggestions, SuggestionNotifier notifier, Clock clock) {
        this.suggestions = suggestions;
        this.notifier = notifier;
        this.clock = clock;
    }

    @Transactional
    public Long handle(SendSuggestionCommand command) {
        Instant now = clock.instant();
        if (command.authorId() != null
                && suggestions.countByAuthorSince(command.authorId(), now.minus(Duration.ofDays(1))) >= DAILY_LIMIT)
            throw new DailySuggestionLimitException(DAILY_LIMIT);
        Suggestion saved = suggestions.save(Suggestion.send(command.authorId(), command.text(), now));
        try {
            notifier.notifyTeam(saved);
        } catch (RuntimeException ex) {
            log.warn("No se pudo enviar la sugerencia {} por correo: {}", saved.getId(), ex.getMessage());
        }
        return saved.getId();
    }
}
