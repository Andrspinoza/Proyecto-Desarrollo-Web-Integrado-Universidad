package com.utp.quesale.subscriptions.infrastructure.payments;

import com.utp.quesale.subscriptions.domain.exceptions.PaymentDeclinedException;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentsDisabledException;
import com.utp.quesale.subscriptions.domain.services.PaymentGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CulqiPaymentGateway implements PaymentGateway {
    private static final Logger log = LoggerFactory.getLogger(CulqiPaymentGateway.class);
    static final String UNAVAILABLE = "No pudimos comunicarnos con la pasarela de pago. Intenta de nuevo en unos minutos.";
    static final String NEEDS_AUTHENTICATION = "Tu banco pide una verificación adicional para esta tarjeta. Prueba con otra tarjeta o con Yape.";

    private final String secretKey;
    private final RestClient client;

    public CulqiPaymentGateway(@Value("${app.payments.culqi.secret-key:}") String secretKey,
                               @Value("${app.payments.culqi.base-url:https://api.culqi.com/v2}") String baseUrl) {
        this.secretKey = secretKey == null ? "" : secretKey.strip();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(30));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    public boolean isEnabled() {
        return !secretKey.isEmpty();
    }

    @Override
    @SuppressWarnings("unchecked")
    public String charge(ChargeRequest request) {
        if (!isEnabled()) throw new PaymentsDisabledException();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("amount", request.amountInCents());
        body.put("currency_code", request.currency());
        body.put("email", request.email());
        body.put("source_id", request.sourceToken());
        body.put("description", request.description());
        body.put("metadata", Map.of("student_id", String.valueOf(request.studentId())));
        try {
            Map<String, Object> response = client.post().uri("/charges")
                    .header("Authorization", "Bearer " + secretKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
            return chargeIdOf(response);
        } catch (RestClientResponseException ex) {
            Map<String, Object> error = ex.getResponseBodyAs(Map.class);
            log.warn("Culqi rechazó el cargo ({}): {}", ex.getStatusCode().value(),
                    error == null ? "sin detalle" : error.get("merchant_message"));
            throw new PaymentDeclinedException(error == null ? null : (String) error.get("user_message"));
        } catch (RestClientException ex) {
            log.warn("No se pudo contactar a Culqi: {}", ex.getMessage());
            throw new PaymentDeclinedException(UNAVAILABLE);
        }
    }

    static String chargeIdOf(Map<String, Object> response) {
        if (response == null) throw new PaymentDeclinedException(UNAVAILABLE);
        if (response.get("action_code") != null) throw new PaymentDeclinedException(NEEDS_AUTHENTICATION);
        Object id = response.get("id");
        if (!"charge".equals(response.get("object")) || !(id instanceof String chargeId) || chargeId.isBlank())
            throw new PaymentDeclinedException((String) response.get("user_message"));
        return chargeId;
    }
}
