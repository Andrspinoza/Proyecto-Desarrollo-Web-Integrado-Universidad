package com.utp.quesale.communities.interfaces.controllers;

import com.utp.quesale.communities.application.handlers.commands.CommunityChatCommandHandler;
import com.utp.quesale.communities.application.handlers.queries.ListCommunityChatQueryHandler;
import com.utp.quesale.communities.application.queries.ListCommunityChatQuery;
import com.utp.quesale.communities.interfaces.assemblers.CommunityChatMessageResourceAssembler;
import com.utp.quesale.communities.interfaces.resources.CommunityChatMessageResource;
import com.utp.quesale.communities.interfaces.resources.SendCommunityChatMessageResource;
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
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/communities/{id}/chat")
@Tag(name = "Community chat", description = "Chat grupal de cada comunidad, solo para sus miembros")
public class CommunityChatController {
    private final CommunityChatCommandHandler commandHandler;
    private final ListCommunityChatQueryHandler queryHandler;

    public CommunityChatController(CommunityChatCommandHandler commandHandler, ListCommunityChatQueryHandler queryHandler) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
    }

    @PostMapping
    @Operation(summary = "Enviar un mensaje al chat de la comunidad (solo miembros)",
            description = "Se guarda y se entrega al instante por WebSocket a cada miembro en /user/queue/communities.")
    public ResponseEntity<CommunityChatMessageResource> send(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                             @PathVariable Long id,
                                                             @Valid @RequestBody SendCommunityChatMessageResource resource) {
        var dto = commandHandler.handle(CommunityChatMessageResourceAssembler.toCommand(id, studentId, resource));
        return ResponseEntity.created(URI.create("/api/v1/communities/" + id + "/chat"))
                .body(CommunityChatMessageResourceAssembler.toResource(dto));
    }

    @GetMapping
    @Operation(summary = "Ver los últimos 100 mensajes del chat de la comunidad, del más antiguo al más reciente (solo miembros)")
    public List<CommunityChatMessageResource> history(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                      @PathVariable Long id) {
        return queryHandler.handle(new ListCommunityChatQuery(id, studentId)).stream()
                .map(CommunityChatMessageResourceAssembler::toResource)
                .toList();
    }
}
