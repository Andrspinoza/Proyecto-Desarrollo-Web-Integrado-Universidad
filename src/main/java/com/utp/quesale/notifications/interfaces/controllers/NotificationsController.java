package com.utp.quesale.notifications.interfaces.controllers;

import com.utp.quesale.notifications.application.handlers.NotificationsHandler;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@Tag(name = "Notifications", description = "Avisos de solicitudes, mensajes, planes, juegos, confesiones y visitas")
public class NotificationsController {
    private final NotificationsHandler handler;

    public NotificationsController(NotificationsHandler handler) {
        this.handler = handler;
    }

    @GetMapping
    @Operation(summary = "Mis avisos recientes y cuántos no he leído",
            description = "Las visitas al perfil solo muestran la inicial y una foto borrosa en el plan gratis; las respuestas a confesiones nunca muestran a su autor.")
    public NotificationsHandler.InboxDto inbox(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return handler.inbox(studentId);
    }

    @PostMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Marcar todos como leídos")
    public void readAll(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        handler.markAllRead(studentId);
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Marcar un aviso como leído")
    public void read(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        handler.markRead(studentId, id);
    }
}
