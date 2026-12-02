package com.utp.quesale.shared.infrastructure;

import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureDisabledException;
import com.utp.quesale.shared.infrastructure.features.EnvironmentFeatureFlags;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.*;

class EnvironmentFeatureFlagsTest {

    @Test
    @DisplayName("Una función sin configurar está apagada")
    void offByDefault() {
        EnvironmentFeatureFlags flags = new EnvironmentFeatureFlags(new MockEnvironment());

        assertFalse(flags.isEnabled(Feature.MOMENTS));
        assertFalse(flags.snapshot().get("moments"));
        assertThrows(FeatureDisabledException.class, () -> flags.require(Feature.MOMENTS));
    }

    @Test
    @DisplayName("Se enciende con la propiedad app.features.<nombre>")
    void turnsOnWithProperty() {
        EnvironmentFeatureFlags flags = new EnvironmentFeatureFlags(
                new MockEnvironment().withProperty("app.features.moments", "true"));

        assertTrue(flags.isEnabled(Feature.MOMENTS));
        assertTrue(flags.snapshot().get("moments"));
        assertDoesNotThrow(() -> flags.require(Feature.MOMENTS));
    }
}
