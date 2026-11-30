package com.utp.quesale.subscriptions.infrastructure;

import com.sun.net.httpserver.HttpServer;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentDeclinedException;
import com.utp.quesale.subscriptions.domain.exceptions.PaymentsDisabledException;
import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;
import com.utp.quesale.subscriptions.infrastructure.payments.CulqiPaymentGateway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class CulqiPaymentGatewayTest {
    private static final ChargeRequest REQUEST =
            new ChargeRequest(500, "PEN", "ana@utp.edu.pe", "tkn_test_abc123", "Campus 30 días", 7L);

    private HttpServer server;
    private final AtomicReference<String> receivedBody = new AtomicReference<>();
    private final AtomicReference<String> receivedAuth = new AtomicReference<>();

    private String fakeCulqi(int status, String response) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v2/charges", exchange -> {
            receivedAuth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            receivedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/v2";
    }

    @AfterEach
    void stop() {
        if (server != null) server.stop(0);
    }

    @Test
    @DisplayName("Envía el cargo con la llave secreta y devuelve el id del cargo")
    void chargesWithSecretKey() throws IOException {
        String url = fakeCulqi(201, "{\"object\":\"charge\",\"id\":\"chr_test_123\",\"outcome\":{\"type\":\"venta_exitosa\"}}");

        String chargeId = new CulqiPaymentGateway("sk_test_secreta", url).charge(REQUEST);

        assertEquals("chr_test_123", chargeId);
        assertEquals("Bearer sk_test_secreta", receivedAuth.get());
        assertTrue(receivedBody.get().contains("\"amount\":500"));
        assertTrue(receivedBody.get().contains("\"currency_code\":\"PEN\""));
        assertTrue(receivedBody.get().contains("\"source_id\":\"tkn_test_abc123\""));
        assertTrue(receivedBody.get().contains("\"email\":\"ana@utp.edu.pe\""));
    }

    @Test
    @DisplayName("Un rechazo de Culqi devuelve su mensaje para el usuario")
    void declineUsesUserMessage() throws IOException {
        String url = fakeCulqi(402, "{\"object\":\"error\",\"type\":\"card_error\",\"user_message\":\"Tu tarjeta no tiene fondos suficientes.\",\"merchant_message\":\"insufficient_funds\"}");

        PaymentDeclinedException error = assertThrows(PaymentDeclinedException.class,
                () -> new CulqiPaymentGateway("sk_test_secreta", url).charge(REQUEST));

        assertEquals("Tu tarjeta no tiene fondos suficientes.", error.getMessage());
    }

    @Test
    @DisplayName("Si el banco pide 3DS se rechaza con un mensaje claro")
    void reviewActionIsDeclined() throws IOException {
        String url = fakeCulqi(200, "{\"action_code\":\"REVIEW\",\"user_message\":\"Validación requerida\"}");

        PaymentDeclinedException error = assertThrows(PaymentDeclinedException.class,
                () -> new CulqiPaymentGateway("sk_test_secreta", url).charge(REQUEST));

        assertTrue(error.getMessage().contains("verificación adicional"));
    }

    @Test
    @DisplayName("Sin respuesta de Culqi el usuario ve que la pasarela no está disponible")
    void unreachableGatewayIsDeclined() {
        PaymentDeclinedException error = assertThrows(PaymentDeclinedException.class,
                () -> new CulqiPaymentGateway("sk_test_secreta", "http://127.0.0.1:1/v2").charge(REQUEST));

        assertTrue(error.getMessage().contains("pasarela"));
    }

    @Test
    @DisplayName("Sin llave secreta la pasarela está apagada")
    void withoutSecretKeyItIsDisabled() {
        CulqiPaymentGateway gateway = new CulqiPaymentGateway("  ", "http://127.0.0.1:1/v2");

        assertFalse(gateway.isEnabled());
        assertThrows(PaymentsDisabledException.class, () -> gateway.charge(REQUEST));
    }
}
