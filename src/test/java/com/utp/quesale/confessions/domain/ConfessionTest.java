package com.utp.quesale.confessions.domain;

import com.utp.quesale.confessions.domain.aggregates.Confession;
import com.utp.quesale.confessions.domain.aggregates.ConfessionReply;
import com.utp.quesale.confessions.domain.exceptions.ConfessionNotYoursException;
import com.utp.quesale.confessions.domain.exceptions.UnsafeConfessionException;
import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ConfessionTest {
    private static final Instant NOW = Instant.parse("2026-12-01T12:00:00Z");

    private static Confession saved() {
        return new Confession(5L, 9L, 1L, "Me da pena hablarle en la biblioteca", ContentStatus.ACTIVE, NOW);
    }

    @Test
    @DisplayName("Publica activa con el texto limpio y guarda la universidad")
    void publishes() {
        Confession confession = Confession.publish(9L, 1L, "  Me gusta alguien de mi salón  ", NOW);

        assertEquals("Me gusta alguien de mi salón", confession.getText());
        assertTrue(confession.isActive());
        assertEquals(9L, confession.getUniversityId());
    }

    @Test
    @DisplayName("Rechaza textos muy cortos, muy largos o autores inválidos")
    void rejectsInvalidText() {
        assertThrows(IllegalArgumentException.class, () -> Confession.publish(9L, 1L, "corto", NOW));
        assertThrows(IllegalArgumentException.class, () -> Confession.publish(9L, 1L, "a".repeat(501), NOW));
        assertThrows(IllegalArgumentException.class, () -> Confession.publish(9L, 0L, "Texto lo bastante largo", NOW));
    }

    @Test
    @DisplayName("El filtro rechaza insultos, teléfonos, correos, enlaces y cuentas, sin importar tildes o mayúsculas")
    void safetyFilter() {
        assertThrows(UnsafeConfessionException.class, () -> Confession.publish(9L, 1L, "Eres una PUTA de verdad", NOW));
        assertThrows(UnsafeConfessionException.class, () -> Confession.publish(9L, 1L, "Escríbeme al 987 654 321 pronto", NOW));
        assertThrows(UnsafeConfessionException.class, () -> Confession.publish(9L, 1L, "Mi correo es juan@gmail para hablar", NOW));
        assertThrows(UnsafeConfessionException.class, () -> Confession.publish(9L, 1L, "Mira esto en www.sitio para ver", NOW));
        assertThrows(UnsafeConfessionException.class, () -> Confession.publish(9L, 1L, "Ese tipo es un maricón total", NOW));
        assertDoesNotThrow(() -> Confession.publish(9L, 1L, "Aprobé cálculo en mi tercer intento, qué alivio", NOW));
    }

    @Test
    @DisplayName("Solo el autor la retira, y una retirada no vuelve a retirarse")
    void onlyAuthorRemoves() {
        Confession confession = saved();

        assertThrows(ConfessionNotYoursException.class, () -> confession.remove(2L));
        confession.remove(1L);
        assertEquals(ContentStatus.REMOVED, confession.getStatus());
        assertThrows(IllegalStateException.class, () -> confession.remove(1L));
    }

    @Test
    @DisplayName("La moderación oculta solo lo activo")
    void hidesOnlyActive() {
        Confession active = saved();
        active.hide();
        assertEquals(ContentStatus.HIDDEN, active.getStatus());

        Confession removed = saved();
        removed.remove(1L);
        removed.hide();
        assertEquals(ContentStatus.REMOVED, removed.getStatus());
    }

    @Test
    @DisplayName("Las respuestas son anónimas y solo el autor de la confesión puede revelarse")
    void replyReveal() {
        Confession confession = saved();

        ConfessionReply anonymous = ConfessionReply.write(confession, 2L, "Ánimo, tú puedes", false, NOW);
        ConfessionReply revealed = ConfessionReply.write(confession, 1L, "Soy yo, gracias por los consejos", true, NOW);

        assertFalse(anonymous.isRevealed());
        assertTrue(revealed.isRevealed());
        assertThrows(IllegalArgumentException.class, () -> ConfessionReply.write(confession, 2L, "Soy el autor", true, NOW));
        assertThrows(IllegalArgumentException.class, () -> ConfessionReply.write(confession, 2L, "  ", false, NOW));
        assertThrows(UnsafeConfessionException.class, () -> ConfessionReply.write(confession, 2L, "Llámame al 987654321", false, NOW));
    }
}
