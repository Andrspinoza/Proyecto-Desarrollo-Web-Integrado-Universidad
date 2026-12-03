package com.utp.quesale.games.application.handlers.commands;

import com.utp.quesale.connections.interfaces.acl.ConnectionsContextFacade;
import com.utp.quesale.games.application.assemblers.GameDtoAssembler;
import com.utp.quesale.games.application.commands.ForfeitGameCommand;
import com.utp.quesale.games.application.commands.PlayMoveCommand;
import com.utp.quesale.games.application.commands.StartGameCommand;
import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.exceptions.ActiveGameAlreadyExistsException;
import com.utp.quesale.games.domain.exceptions.GameNotAllowedException;
import com.utp.quesale.games.domain.exceptions.GameNotFoundException;
import com.utp.quesale.games.domain.repositories.GameRepository;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.shared.domain.events.DomainEventDispatcher;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class GameCommandHandler {
    private final GameRepository games;
    private final ConnectionsContextFacade connections;
    private final ModerationContextFacade moderation;
    private final FeatureFlags features;
    private final DomainEventDispatcher events;
    private final Clock clock;

    public GameCommandHandler(GameRepository games, ConnectionsContextFacade connections,
                              ModerationContextFacade moderation, FeatureFlags features,
                              DomainEventDispatcher events, Clock clock) {
        this.games = games;
        this.connections = connections;
        this.moderation = moderation;
        this.features = features;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public GameDto start(StartGameCommand command) {
        features.require(Feature.GAMES);
        requireMayPlay(command.requesterId(), command.opponentId());
        if (games.existsActiveBetween(command.requesterId(), command.opponentId(), command.type()))
            throw new ActiveGameAlreadyExistsException();
        Game saved = games.save(Game.start(command.type(), command.requesterId(), command.opponentId(), clock.instant()));
        announce(saved);
        return GameDtoAssembler.toDto(saved, command.requesterId());
    }

    @Transactional
    public GameDto play(PlayMoveCommand command) {
        Game game = lockedGameOf(command.gameId(), command.playerId());
        if (game.isTurnExpired(clock.instant())) {
            game.expireTurn(clock.instant());
            Game expired = games.save(game);
            announce(expired);
            return GameDtoAssembler.toDto(expired, command.playerId());
        }
        requireMayPlay(command.playerId(), game.opponentOf(command.playerId()));
        game.play(command.playerId(), command.move(), clock.instant());
        Game saved = games.save(game);
        announce(saved);
        return GameDtoAssembler.toDto(saved, command.playerId());
    }

    @Transactional
    public GameDto forfeit(ForfeitGameCommand command) {
        Game game = lockedGameOf(command.gameId(), command.playerId());
        game.forfeit(command.playerId(), clock.instant());
        Game saved = games.save(game);
        announce(saved);
        return GameDtoAssembler.toDto(saved, command.playerId());
    }

    @Transactional
    public int expireOverdue() {
        java.time.Instant now = clock.instant();
        int expired = 0;
        for (Game candidate : games.findActiveUpdatedBefore(now.minus(java.time.Duration.ofMinutes(3)), 200)) {
            Game game = games.findByIdForUpdate(candidate.getId()).orElse(null);
            if (game == null || !game.isTurnExpired(now)) continue;
            game.expireTurn(now);
            announce(games.save(game));
            expired++;
        }
        return expired;
    }

    private Game lockedGameOf(Long gameId, Long playerId) {
        features.require(Feature.GAMES);
        Game game = games.findByIdForUpdate(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
        if (!game.isParticipant(playerId)) throw new GameNotFoundException(gameId);
        return game;
    }

    private void requireMayPlay(Long studentId, Long otherId) {
        if (studentId.equals(otherId)) throw new IllegalArgumentException("You cannot play against yourself");
        if (!connections.areConnected(studentId, otherId))
            throw new GameNotAllowedException("You can only play with your connections");
        if (moderation.isBlocked(studentId, otherId))
            throw new GameNotAllowedException("You cannot play with this student");
    }

    private void announce(Game saved) {
        saved.markAsUpdated();
        events.dispatch(saved);
    }
}
