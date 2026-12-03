package com.utp.quesale.games.domain.repositories;

import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.valueobjects.GameType;

import java.util.List;
import java.util.Optional;

public interface GameRepository {
    Game save(Game game);

    Optional<Game> findById(Long id);

    Optional<Game> findByIdForUpdate(Long id);

    List<Game> findBetween(Long studentId, Long otherStudentId, int limit);

    List<Game> findActiveUpdatedBefore(java.time.Instant before, int limit);

    boolean existsActiveBetween(Long studentId, Long otherStudentId, GameType type);
}
