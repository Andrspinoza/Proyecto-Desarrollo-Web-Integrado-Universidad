package com.utp.quesale.games.interfaces.controllers;

import com.utp.quesale.games.application.commands.ForfeitGameCommand;
import com.utp.quesale.games.application.commands.PlayMoveCommand;
import com.utp.quesale.games.application.commands.StartGameCommand;
import com.utp.quesale.games.application.handlers.commands.GameCommandHandler;
import com.utp.quesale.games.application.handlers.queries.GameQueryHandler;
import com.utp.quesale.games.application.queries.GetGameQuery;
import com.utp.quesale.games.application.queries.ListGamesQuery;
import com.utp.quesale.games.interfaces.assemblers.GameResourceAssembler;
import com.utp.quesale.games.interfaces.resources.GameResource;
import com.utp.quesale.games.interfaces.resources.PlayMoveResource;
import com.utp.quesale.games.interfaces.resources.StartGameResource;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
@Tag(name = "Games", description = "Juegos por turnos en el chat privado")
public class GamesController {
    private final GameCommandHandler commands;
    private final GameQueryHandler queries;

    public GamesController(GameCommandHandler commands, GameQueryHandler queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @PostMapping
    @Operation(summary = "Invitar a una conexión a jugar",
            description = "type: TIC_TAC_TOE, CONNECT_FOUR, CHESS o SUMMIT_JUMP. Quien invita mueve primero.")
    public ResponseEntity<GameResource> start(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                              @Valid @RequestBody StartGameResource resource) {
        GameResource created = GameResourceAssembler.toResource(
                commands.start(new StartGameCommand(studentId, resource.opponentId(), resource.type())));
        return ResponseEntity.created(URI.create("/api/v1/games/" + created.id())).body(created);
    }

    @GetMapping
    @Operation(summary = "Mis partidas recientes con una persona")
    public List<GameResource> between(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                      @RequestParam("with") Long otherStudentId) {
        return queries.handle(new ListGamesQuery(studentId, otherStudentId)).stream()
                .map(GameResourceAssembler::toResource).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver una partida con mis jugadas legales")
    public GameResource get(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return GameResourceAssembler.toResource(queries.handle(new GetGameQuery(id, studentId)));
    }

    @PostMapping("/{id}/moves")
    @Operation(summary = "Jugar mi turno",
            description = "Michi: celda 0-8. Cuatro en línea: columna 0-6. Ajedrez: e2e4 o e7e8q. Salto a la cima: puntaje.")
    public GameResource move(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id,
                             @Valid @RequestBody PlayMoveResource resource) {
        return GameResourceAssembler.toResource(commands.play(new PlayMoveCommand(id, studentId, resource.move())));
    }

    @PostMapping("/{id}/forfeit")
    @Operation(summary = "Rendirme y dar la victoria al otro")
    public GameResource forfeit(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return GameResourceAssembler.toResource(commands.forfeit(new ForfeitGameCommand(id, studentId)));
    }
}
