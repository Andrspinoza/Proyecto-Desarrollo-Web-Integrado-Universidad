package com.utp.quesale.subscriptions.infrastructure.payments;

import com.utp.quesale.subscriptions.domain.exceptions.PaymentDeclinedException;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentsDisabledException;
import com.utp.quesale.subscriptions.domain.services.RecurringGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class CulqiRecurringGateway implements RecurringGateway {
    private static final Logger log = LoggerFactory.getLogger(CulqiRecurringGateway.class);
    private static final int MONTHLY = 3;

    private final String secretKey;
    private final RestClient client;

    public CulqiRecurringGateway(@Value("${app.payments.culqi.secret-key:}") String secretKey,
                                 @Value("${app.payments.culqi.base-url:https://api.culqi.com/v2}") String baseUrl) {
        this.secretKey = secretKey == null ? "" : secretKey.strip();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(30));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    @Override
    public String subscribe(RecurringRequest request) {
        if (secretKey.isEmpty()) throw new PaymentsDisabledException();
        String planId = planId(request.plan());
        String customerId = customerId(request);
        String cardId = idOf(call(HttpMethod.POST, "/cards",
                Map.of("customer_id", customerId, "token_id", request.cardToken())));
        return idOf(call(HttpMethod.POST, "/recurrent/subscriptions/create",
                Map.of("card_id", cardId, "plan_id", planId, "tyc", true,
                        "metadata", Map.of("student_id", String.valueOf(request.studentId())))));
    }

    @Override
    public void cancel(String recurringId) {
        if (secretKey.isEmpty()) throw new PaymentsDisabledException();
        call(HttpMethod.DELETE, "/recurrent/subscriptions/" + recurringId, null);
    }

    @Override
    public State state(String recurringId) {
        if (secretKey.isEmpty()) return State.unknown();
        try {
            Map<String, Object> body = call(HttpMethod.GET, "/recurrent/subscriptions/" + recurringId, null);
            Object next = body.get("next_billing_date");
            if (!(next instanceof Number number) || number.longValue() <= 0) return new State(true, Optional.empty());
            long value = number.longValue();
            Instant date = value > 100_000_000_000L ? Instant.ofEpochMilli(value) : Instant.ofEpochSecond(value);
            return new State(true, Optional.of(date));
        } catch (PaymentDeclinedException ex) {
            return State.unknown();
        }
    }

    private String planId(Plan plan) {
        String shortName = "quesale-" + plan.name().toLowerCase().replace('_', '-') + "-" + plan.priceInCents();
        return findByField(call(HttpMethod.GET, "/recurrent/plans?limit=100", null), "short_name", shortName)
                .orElseGet(() -> idOf(call(HttpMethod.POST, "/recurrent/plans/create", Map.of(
                        "name", "QueSale " + plan.name() + " mensual",
                        "short_name", shortName,
                        "description", "Suscripcion mensual de QueSale",
                        "amount", plan.priceInCents(),
                        "currency", "PEN",
                        "interval_unit_time", MONTHLY,
                        "interval_count", 0,
                        "initial_cycles", Map.of("count", 0, "has_initial_charge", false, "amount", 0,
                                "interval_unit_time", MONTHLY)))));
    }

    private String customerId(RecurringRequest request) {
        try {
            return idOf(call(HttpMethod.POST, "/customers", Map.of(
                    "first_name", request.firstName(),
                    "last_name", request.lastName(),
                    "email", request.email(),
                    "address", request.address(),
                    "address_city", request.city(),
                    "country_code", "PE",
                    "phone_number", request.phone())));
        } catch (PaymentDeclinedException ex) {
            return findByField(call(HttpMethod.GET, "/customers?email=" + request.email(), null), "email", request.email())
                    .orElseThrow(() -> ex);
        }
    }

    private static Optional<String> findByField(Map<String, Object> page, String field, String expected) {
        if (!(page.get("data") instanceof List<?> items)) return Optional.empty();
        return items.stream()
                .filter(item -> item instanceof Map<?, ?> map && expected.equalsIgnoreCase(String.valueOf(map.get(field))))
                .map(item -> String.valueOf(((Map<?, ?>) item).get("id")))
                .findFirst();
    }

    private static String idOf(Map<String, Object> response) {
        if (response.get("action_code") != null)
            throw new PaymentDeclinedException(CulqiPaymentGateway.NEEDS_AUTHENTICATION);
        if (response.get("id") instanceof String id && !id.isBlank()) return id;
        throw new PaymentDeclinedException((String) response.get("user_message"));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> call(HttpMethod method, String path, Object body) {
        try {
            RestClient.RequestBodySpec spec = client.method(method).uri(path)
                    .header("Authorization", "Bearer " + secretKey);
            if (body != null) spec.contentType(MediaType.APPLICATION_JSON).body(body);
            Map<String, Object> response = spec.retrieve().body(Map.class);
            return response == null ? Map.of() : response;
        } catch (RestClientResponseException ex) {
            Map<String, Object> error = ex.getResponseBodyAs(Map.class);
            log.warn("Culqi respondió {} en {} {}: {}", ex.getStatusCode().value(), method, path.split("\\?")[0],
                    error == null ? "sin detalle" : error.get("merchant_message"));
            String message = error == null ? null : (String) error.get("user_message");
            if (message == null && error != null) message = (String) error.get("merchant_message");
            throw new PaymentDeclinedException(message);
        } catch (RestClientException ex) {
            log.warn("No se pudo contactar a Culqi: {}", ex.getMessage());
            throw new PaymentDeclinedException(CulqiPaymentGateway.UNAVAILABLE);
        }
    }
}
