package com.utp.quesale.shared.domain.features;

import java.util.Map;

public interface FeatureFlags {
    boolean isEnabled(Feature feature);

    Map<String, Boolean> snapshot();

    default void require(Feature feature) {
        if (!isEnabled(feature)) throw new FeatureDisabledException(feature);
    }
}
