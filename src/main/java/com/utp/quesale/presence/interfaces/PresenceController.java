package com.utp.quesale.presence.interfaces;

import com.utp.quesale.presence.application.PresenceService;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/presence")
@Tag(name = "Presence", description = "Estado de conexión entre estudiantes conectados")
public class PresenceController {
    private final PresenceService service;
    public PresenceController(PresenceService service) { this.service = service; }

    @PostMapping("/ping")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Registrar actividad de mi sesión")
    public void ping(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) { service.ping(studentId); }

    @GetMapping
    @Operation(summary = "Consultar presencia de mis conexiones")
    public List<PresenceService.PresenceResult> get(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                    @RequestParam List<Long> ids) {
        return service.get(studentId, ids);
    }
}
