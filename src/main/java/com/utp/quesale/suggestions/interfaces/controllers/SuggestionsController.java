package com.utp.quesale.suggestions.interfaces.controllers;

import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import com.utp.quesale.suggestions.application.commands.SendSuggestionCommand;
import com.utp.quesale.suggestions.application.handlers.SuggestionCommandHandler;
import com.utp.quesale.suggestions.interfaces.resources.SendSuggestionResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/suggestions")
@Tag(name = "Suggestions", description = "Buzón privado de sugerencias")
public class SuggestionsController {
    private final SuggestionCommandHandler handler;

    public SuggestionsController(SuggestionCommandHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar una sugerencia", description = "Con o sin sesión. Solo la recibe el equipo por correo; con sesión, hasta 5 por día.")
    public Map<String, Long> send(@RequestHeader(value = RequestHeaders.STUDENT_ID, required = false) Long studentId,
                                  @Valid @RequestBody SendSuggestionResource resource) {
        return Map.of("id", handler.handle(new SendSuggestionCommand(studentId, resource.text())));
    }
}
