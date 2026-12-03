package com.utp.quesale.games.infrastructure;

import com.utp.quesale.games.domain.aggregates.Game;
import com.utp.quesale.games.domain.valueobjects.GameStatus;
import com.utp.quesale.games.domain.valueobjects.GameType;
import com.utp.quesale.games.infrastructure.persistence.jpa.adapters.GameRepositoryAdapter;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(GameRepositoryAdapter.class)
class GameRepositoryAdapterTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    @Autowired
    private GameRepositoryAdapter games;
    @Autowired
    private EntityManager entityManager;

    private Long one;
    private Long two;
    private Long three;

    @BeforeEach
    void setUp() {
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Juegos U");
        university.setEmailDomain("juegos.edu");
        university.setActive(true);
        university.setCreatedAt(NOW);
        entityManager.persist(university);
        one = student(university, "a@juegos.edu", "20261201");
        two = student(university, "b@juegos.edu", "20261202");
        three = student(university, "c@juegos.edu", "20261203");
    }

    @Test
    @DisplayName("Guarda una partida, juega y la vuelve a leer con estado, turno y ganador")
    void savesAndReloadsAMatch() {
        Game saved = games.save(Game.start(GameType.CONNECT_FOUR, one, two, NOW));
        entityManager.flush();
        entityManager.clear();

        Game loaded = games.findById(saved.getId()).orElseThrow();
        loaded.play(one, "3", NOW.plusSeconds(5));
        games.save(loaded);
        entityManager.flush();
        entityManager.clear();

        Game again = games.findByIdForUpdate(saved.getId()).orElseThrow();
        assertEquals(GameType.CONNECT_FOUR, again.getType());
        assertEquals(GameStatus.ACTIVE, again.getStatus());
        assertEquals(two, again.turnPlayerId());
        assertEquals('R', again.getState().charAt(5 * 7 + 3));
        assertEquals(NOW.plusSeconds(5), again.getUpdatedAt());
    }

    @Test
    @DisplayName("Guarda el ganador y el estado final de una partida cerrada")
    void savesFinishedMatch() {
        Game game = Game.start(GameType.SUMMIT_JUMP, one, two, NOW);
        game.play(one, "100", NOW);
        game.play(two, "900", NOW);
        Game saved = games.save(game);
        entityManager.flush();
        entityManager.clear();

        Game loaded = games.findById(saved.getId()).orElseThrow();

        assertEquals(GameStatus.FINISHED, loaded.getStatus());
        assertEquals(two, loaded.getWinnerId());
        assertEquals("100:900", loaded.getState());
    }

    @Test
    @DisplayName("Lista las partidas entre dos estudiantes sin importar quién invitó, y detecta las activas por tipo")
    void listsBetweenTwoStudents() {
        Game first = games.save(Game.start(GameType.TIC_TAC_TOE, one, two, NOW));
        Game second = games.save(Game.start(GameType.CHESS, two, one, NOW.plusSeconds(10)));
        games.save(Game.start(GameType.CHESS, one, three, NOW));
        entityManager.flush();
        entityManager.clear();

        List<Game> between = games.findBetween(one, two, 10);

        assertEquals(List.of(second.getId(), first.getId()), between.stream().map(Game::getId).toList());
        assertEquals(1, games.findBetween(two, one, 1).size());
        assertTrue(games.existsActiveBetween(one, two, GameType.TIC_TAC_TOE));
        assertTrue(games.existsActiveBetween(two, one, GameType.CHESS));
        assertFalse(games.existsActiveBetween(one, two, GameType.CONNECT_FOUR));
        assertFalse(games.existsActiveBetween(two, three, GameType.CHESS));
        assertEquals(2, games.findActiveUpdatedBefore(NOW.plusSeconds(5), 10).size());
        assertEquals(1, games.findActiveUpdatedBefore(NOW.plusSeconds(5), 1).size());
    }

    private Long student(UniversityJpaEntity university, String email, String recordId) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(recordId);
        student.setUniversity(university);
        student.setEmail(email);
        student.setFirstName("Estudiante");
        student.setLastName("Prueba");
        student.setCreatedAt(NOW);
        entityManager.persist(student);
        return student.getId();
    }
}
