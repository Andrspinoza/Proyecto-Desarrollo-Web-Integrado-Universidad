package com.utp.quesale.subscriptions.interfaces.controllers;

import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import com.utp.quesale.subscriptions.application.commands.CancelSubscriptionCommand;
import com.utp.quesale.subscriptions.application.commands.SubscribeCommand;
import com.utp.quesale.subscriptions.application.handlers.commands.SubscriptionCommandHandler;
import com.utp.quesale.subscriptions.application.handlers.queries.GetMySubscriptionQueryHandler;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.interfaces.assemblers.SubscriptionResourceAssembler;
import com.utp.quesale.subscriptions.interfaces.resources.SubscribeResource;
import com.utp.quesale.subscriptions.interfaces.resources.SubscriptionResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscriptions", description = "Plan del estudiante. Con Culqi configurado, los planes de pago se activan pagando en /subscriptions/payments")
public class SubscriptionsController {
    private final SubscriptionCommandHandler commandHandler;
    private final GetMySubscriptionQueryHandler queryHandler;

    public SubscriptionsController(SubscriptionCommandHandler commandHandler, GetMySubscriptionQueryHandler queryHandler) {
        this.commandHandler = commandHandler;
        this.queryHandler = queryHandler;
    }

    @GetMapping("/me")
    @Operation(summary = "Mi plan vigente y sus límites", description = "Sin suscripción activa, el plan es FREE.")
    public SubscriptionResource me(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return SubscriptionResourceAssembler.toResourceFromDto(queryHandler.handle(new GetMySubscriptionQuery(studentId)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Activar un plan sin pago (solo cuando Culqi no está configurado, para pruebas locales)",
            description = "Con Culqi configurado responde 409 y hay que pagar en /subscriptions/payments. Con una suscripción activa responde 409. FREE no es un plan al que suscribirse (400).")
    public SubscriptionResource subscribe(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                          @Valid @RequestBody SubscribeResource resource) {
        return SubscriptionResourceAssembler.toResourceFromDto(
                commandHandler.handle(new SubscribeCommand(studentId, resource.plan())));
    }

    @PatchMapping("/me/cancel")
    @Operation(summary = "Cancelar mi suscripción y volver a FREE")
    public SubscriptionResource cancel(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return SubscriptionResourceAssembler.toResourceFromDto(
                commandHandler.handle(new CancelSubscriptionCommand(studentId)));
    }
}
