package com.utp.quesale.games.infrastructure.persistence.jpa.entities;

import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "games", indexes = {
        @Index(name = "idx_game_player_one", columnList = "player_one_id"),
        @Index(name = "idx_game_player_two", columnList = "player_two_id")})
public class GameJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GameType type;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_one_id", nullable = false, foreignKey = @ForeignKey(name = "fk_game_player_one"))
    private StudentJpaEntity playerOne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_two_id", nullable = false, foreignKey = @ForeignKey(name = "fk_game_player_two"))
    private StudentJpaEntity playerTwo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private GameStatus status;

    @Column(nullable = false, length = 120)
    private String state;

    @Column(name = "turn_index", nullable = false)
    private int turnIndex;

    @Column(name = "winner_id")
    private Long winnerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
