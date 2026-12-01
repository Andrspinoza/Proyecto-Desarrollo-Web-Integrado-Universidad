package com.utp.quesale.subscriptions.infrastructure;

import com.sun.net.httpserver.HttpServer;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;
import com.utp.quesale.subscriptions.infrastructure.payments.CulqiRecurringGateway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CulqiRecurringGatewayTest {
    private HttpServer server;
    private final List<String> calls = new ArrayList<>();

    private CulqiRecurringGateway gateway() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v2", exchange -> {
            String path = exchange.getRequestURI().getPath().substring(3);
            String method = exchange.getRequestMethod();
            calls.add(method + " " + path);
            exchange.getRequestBody().readAllBytes();
            String body = switch (method + " " + path) {
                case "GET /recurrent/plans" -> "{\"data\":[]}";
                case "POST /recurrent/plans/create" -> "{\"id\":\"pln_test_1\"}";
                case "POST /customers" -> "{\"id\":\"cus_test_1\"}";
                case "POST /cards" -> "{\"id\":\"crd_test_1\"}";
                case "POST /recurrent/subscriptions/create" -> "{\"id\":\"sxn_test_1\"}";
                case "GET /recurrent/subscriptions/sxn_test_1" -> "{\"status\":3,\"next_billing_date\":1800000000}";
                default -> "{}";
            };
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return new CulqiRecurringGateway("sk_test_x", "http://127.0.0.1:" + server.getAddress().getPort() + "/v2");
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    @DisplayName("Crea plan, cliente, tarjeta y suscripción en ese orden")
    void createsTheSubscription() throws IOException {
        String id = gateway().subscribe(new RecurringRequest(1L, Plan.CAMPUS, "tkn_test_abc", "ana@utp.edu.pe",
                "Ana", "Perez", "999888777", "Av. Arequipa 123", "Lima"));

        assertEquals("sxn_test_1", id);
        assertEquals(List.of("GET /recurrent/plans", "POST /recurrent/plans/create", "POST /customers",
                "POST /cards", "POST /recurrent/subscriptions/create"), calls);
    }

    @Test
    @DisplayName("Lee la fecha del siguiente cobro y cancela la suscripción")
    void readsStateAndCancels() throws IOException {
        CulqiRecurringGateway gateway = gateway();

        assertEquals(Instant.ofEpochSecond(1_800_000_000L), gateway.state("sxn_test_1").nextBilling().orElseThrow());
        gateway.cancel("sxn_test_1");

        assertTrue(calls.contains("DELETE /recurrent/subscriptions/sxn_test_1"));
    }
}
