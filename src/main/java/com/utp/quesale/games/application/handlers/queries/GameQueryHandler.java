package com.utp.quesale.games.application.handlers.queries;

import com.utp.quesale.games.application.assemblers.GameDtoAssembler;
import com.utp.quesale.games.application.dtos.GameDto;
import com.utp.quesale.games.application.queries.GetGameQuery;
import com.utp.quesale.games.application.queries.ListGamesQuery;
import com.utp.quesale.games.domain.exceptions.GameNotFoundException;
import com.utp.quesale.games.domain.repositories.GameRepository;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameQueryHandler {
    public static final int RECENT = 20;

    private final GameRepository games;
    private final FeatureFlags features;

    public GameQueryHandler(GameRepository games, FeatureFlags features) {
        this.games = games;
        this.features = features;
    }

    @Transactional(readOnly = true)
    public GameDto handle(GetGameQuery query) {
        features.require(Feature.GAMES);
        return games.findById(query.gameId())
                .filter(game -> game.isParticipant(query.requesterId()))
                .map(game -> GameDtoAssembler.toDto(game, query.requesterId()))
                .orElseThrow(() -> new GameNotFoundException(query.gameId()));
    }

    @Transactional(readOnly = true)
    public List<GameDto> handle(ListGamesQuery query) {
        features.require(Feature.GAMES);
        return games.findBetween(query.requesterId(), query.otherStudentId(), RECENT).stream()
                .map(game -> GameDtoAssembler.toDto(game, query.requesterId()))
                .toList();
    }
}
