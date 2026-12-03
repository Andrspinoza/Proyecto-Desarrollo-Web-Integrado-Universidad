package com.utp.quesale.games.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.games.infrastructure.persistence.jpa.entities.GameJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GameJpaRepository extends JpaRepository<GameJpaEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from GameJpaEntity g where g.id = :id")
    Optional<GameJpaEntity> findByIdForUpdate(@Param("id") Long id);

    @Query("select g from GameJpaEntity g where (g.playerOne.id = :a and g.playerTwo.id = :b) or (g.playerOne.id = :b and g.playerTwo.id = :a) order by g.updatedAt desc, g.id desc")
    List<GameJpaEntity> findBetween(@Param("a") Long a, @Param("b") Long b, Pageable pageable);

    @Query("select g from GameJpaEntity g where g.status = :status and g.updatedAt < :before order by g.updatedAt asc")
    List<GameJpaEntity> findStale(@Param("status") GameStatus status, @Param("before") java.time.Instant before, Pageable pageable);

    @Query("select count(g) > 0 from GameJpaEntity g where g.type = :type and g.status = :status and ((g.playerOne.id = :a and g.playerTwo.id = :b) or (g.playerOne.id = :b and g.playerTwo.id = :a))")
    boolean existsBetweenWithStatus(@Param("a") Long a, @Param("b") Long b, @Param("type") GameType type, @Param("status") GameStatus status);
}
