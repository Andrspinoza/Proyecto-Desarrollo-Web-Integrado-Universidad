package com.utp.quesale.shared.domain.features;

import java.util.Locale;

public enum Feature {
    MOMENTS,
    GAMES;

    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
