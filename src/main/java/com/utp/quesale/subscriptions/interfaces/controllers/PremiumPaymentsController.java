package com.utp.quesale.subscriptions.interfaces.controllers;

import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import com.utp.quesale.subscriptions.application.commands.PayPremiumCommand;
import com.utp.quesale.subscriptions.application.handlers.commands.PremiumPaymentCommandHandler;
import com.utp.quesale.subscriptions.domain.services.PaymentGateway;
import com.utp.quesale.subscriptions.interfaces.assemblers.SubscriptionResourceAssembler;
import com.utp.quesale.subscriptions.interfaces.resources.PayPremiumResource;
import com.utp.quesale.subscriptions.interfaces.resources.SubscriptionResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/subscriptions/payments")
@Tag(name = "Payments", description = "Pago de planes con Culqi: prepago de 30 días con tarjeta o Yape")
public class PremiumPaymentsController {
    private final PremiumPaymentCommandHandler handler;
    private final PaymentGateway gateway;
    private final String publicKey;

    public PremiumPaymentsController(PremiumPaymentCommandHandler handler, PaymentGateway gateway,
                                     @Value("${app.payments.culqi.public-key:}") String publicKey) {
        this.handler = handler;
        this.gateway = gateway;
        this.publicKey = publicKey == null ? "" : publicKey.strip();
    }

    public record PaymentsConfigResource(boolean enabled, String publicKey) {}

    @GetMapping("/config")
    @Operation(summary = "Saber si los pagos están activos y obtener la llave pública de Culqi")
    public PaymentsConfigResource config() {
        boolean enabled = gateway.isEnabled() && !publicKey.isEmpty();
        return new PaymentsConfigResource(enabled, enabled ? publicKey : null);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Pagar un plan por 30 días con el token de Culqi",
            description = "Cobra el precio del plan con el token de tarjeta (tkn_) o de Yape (ype_). Si ya tienes ese plan activo, suma 30 días. "
                    + "Un pago rechazado responde 409 con el mensaje de Culqi para el usuario.")
    public SubscriptionResource pay(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                    @Valid @RequestBody PayPremiumResource resource) {
        return SubscriptionResourceAssembler.toResourceFromDto(handler.handle(
                new PayPremiumCommand(studentId, resource.plan(), resource.token(), resource.email())));
    }
}
