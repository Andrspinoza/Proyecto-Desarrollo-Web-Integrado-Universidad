package com.utp.quesale.connections.interfaces.controllers;

import com.utp.quesale.connections.application.dtos.AdmirersDto;
import com.utp.quesale.connections.application.handlers.queries.AdmirersQueryHandler;
import com.utp.quesale.connections.interfaces.resources.AdmirerResource;
import com.utp.quesale.connections.interfaces.resources.AdmirersResource;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/v1/connections/admirers")
@Tag(name = "Connections", description = "Solicitudes de conexión entre estudiantes")
public class AdmirersController {
    private static final String BASE = "/api/v1/connections/admirers/";
    private final AdmirersQueryHandler handler;

    public AdmirersController(AdmirersQueryHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    @Operation(summary = "Cuántas personas me enviaron solicitud y, con un plan de pago, quiénes",
            description = "En FREE solo llegan el número y las miniaturas difuminadas (teaserUrls).")
    public AdmirersResource find(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        AdmirersDto dto = handler.handle(studentId);
        return new AdmirersResource(dto.count(), dto.unlocked(),
                IntStream.range(0, dto.count()).mapToObj(index -> BASE + index + "/teaser").toList(),
                dto.admirers().stream().map(item -> new AdmirerResource(item.connectionId(), item.studentId(),
                        item.firstName(), item.requestedAt())).toList());
    }

    @GetMapping(value = "/{index}/teaser", produces = MediaType.IMAGE_PNG_VALUE)
    @Operation(summary = "Miniatura de 10 x 10 píxeles de quien me envió la solicitud número index",
            description = "Sin foto responde 404.")
    public ResponseEntity<byte[]> teaser(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                         @PathVariable int index) {
        return handler.teaser(studentId, index)
                .map(bytes -> ResponseEntity.ok()
                        .cacheControl(CacheControl.maxAge(Duration.ofMinutes(5)).cachePrivate())
                        .contentType(MediaType.IMAGE_PNG)
                        .body(bytes))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
