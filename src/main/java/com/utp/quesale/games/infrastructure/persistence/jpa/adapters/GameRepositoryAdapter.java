package com.utp.quesale.games.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.repositories.GameRepository;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.games.infrastructure.persistence.jpa.entities.GameJpaEntity;
import com.utp.quesale.games.infrastructure.persistence.jpa.repositories.GameJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class GameRepositoryAdapter implements GameRepository {
    private final GameJpaRepository repository;
    private final EntityManager entityManager;

    public GameRepositoryAdapter(GameJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public Game save(Game game) {
        GameJpaEntity entity = new GameJpaEntity();
        entity.setId(game.getId());
        entity.setType(game.getType());
        entity.setPlayerOne(entityManager.getReference(StudentJpaEntity.class, game.getPlayerOneId()));
        entity.setPlayerTwo(entityManager.getReference(StudentJpaEntity.class, game.getPlayerTwoId()));
        entity.setStatus(game.getStatus());
        entity.setState(game.getState());
        entity.setTurnIndex(game.getTurnIndex());
        entity.setWinnerId(game.getWinnerId());
        entity.setCreatedAt(game.getCreatedAt());
        entity.setUpdatedAt(game.getUpdatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Game> findById(Long id) {
        return repository.findById(id).map(GameRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<Game> findByIdForUpdate(Long id) {
        return repository.findByIdForUpdate(id).map(GameRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Game> findBetween(Long studentId, Long otherStudentId, int limit) {
        return repository.findBetween(studentId, otherStudentId, PageRequest.of(0, limit)).stream()
                .map(GameRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Game> findActiveUpdatedBefore(java.time.Instant before, int limit) {
        return repository.findStale(GameStatus.ACTIVE, before, PageRequest.of(0, limit)).stream()
                .map(GameRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsActiveBetween(Long studentId, Long otherStudentId, GameType type) {
        return repository.existsBetweenWithStatus(studentId, otherStudentId, type, GameStatus.ACTIVE);
    }

    private static Game toDomain(GameJpaEntity entity) {
        return new Game(entity.getId(), entity.getType(), entity.getPlayerOne().getId(), entity.getPlayerTwo().getId(),
                entity.getStatus(), entity.getState(), entity.getTurnIndex(), entity.getWinnerId(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
