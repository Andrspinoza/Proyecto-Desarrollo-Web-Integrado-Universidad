package com.utp.quesale.connections.domain;

import com.utp.quesale.connections.domain.exceptions.RequestQuotaExceededException;
import com.utp.quesale.connections.domain.services.RequestQuota;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class RequestQuotaTest {

    @Test
    @DisplayName("El plan gratis permite 5 solicitudes a la misma universidad y 2 a otras cada 48 horas")
    void freeQuota() {
        assertEquals(Duration.ofHours(48), RequestQuota.WINDOW);
        assertDoesNotThrow(() -> RequestQuota.check(true, 4, 2));
        assertThrows(RequestQuotaExceededException.class, () -> RequestQuota.check(true, 5, 0));
        assertDoesNotThrow(() -> RequestQuota.check(false, 5, 1));
        assertThrows(RequestQuotaExceededException.class, () -> RequestQuota.check(false, 0, 2));
    }
}
