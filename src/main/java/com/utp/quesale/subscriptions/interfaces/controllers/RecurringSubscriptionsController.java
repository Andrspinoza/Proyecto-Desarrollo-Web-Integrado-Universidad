package com.utp.quesale.subscriptions.interfaces.controllers;

import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import com.utp.quesale.subscriptions.application.handlers.commands.RecurringSubscriptionCommandHandler;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;
import com.utp.quesale.subscriptions.interfaces.assemblers.SubscriptionResourceAssembler;
import com.utp.quesale.subscriptions.interfaces.resources.SubscriptionResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscriptions/recurring")
@Tag(name = "Payments", description = "Pago de planes con Culqi")
public class RecurringSubscriptionsController {
    private final RecurringSubscriptionCommandHandler handler;

    public RecurringSubscriptionsController(RecurringSubscriptionCommandHandler handler) {
        this.handler = handler;
    }

    public record SubscribeRecurringResource(
            @NotNull Plan plan,
            @NotBlank String token,
            @NotBlank @Email String email,
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Pattern(regexp = "[0-9]{9}") String phone,
            @NotBlank String address,
            @NotBlank String city) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Suscribirse con cobro mensual automático (solo tarjeta)",
            description = "Crea el cliente, la tarjeta y la suscripción en Culqi. Con un plan activo responde 409.")
    public SubscriptionResource subscribe(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                          @Valid @RequestBody SubscribeRecurringResource body) {
        return SubscriptionResourceAssembler.toResourceFromDto(handler.handle(new RecurringRequest(studentId,
                body.plan(), body.token(), body.email(), body.firstName(), body.lastName(), body.phone(),
                body.address(), body.city())));
    }
}
