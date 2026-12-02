package com.utp.quesale.shared.domain.features;

import com.utp.quesale.shared.domain.exceptions.ResourceNotFoundException;

public class FeatureDisabledException extends ResourceNotFoundException {
    public FeatureDisabledException(Feature feature) {
        super("Feature is not available: " + feature.key());
    }
}
