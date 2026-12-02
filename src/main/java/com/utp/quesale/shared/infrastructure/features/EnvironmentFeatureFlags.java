package com.utp.quesale.shared.infrastructure.features;

import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class EnvironmentFeatureFlags implements FeatureFlags {
    private static final String PREFIX = "app.features.";

    private final Environment environment;

    public EnvironmentFeatureFlags(Environment environment) {
        this.environment = environment;
    }

    @Override
    public boolean isEnabled(Feature feature) {
        return Boolean.TRUE.equals(environment.getProperty(PREFIX + feature.key(), Boolean.class, false));
    }

    @Override
    public Map<String, Boolean> snapshot() {
        Map<String, Boolean> flags = new LinkedHashMap<>();
        for (Feature feature : Feature.values()) flags.put(feature.key(), isEnabled(feature));
        return flags;
    }
}
