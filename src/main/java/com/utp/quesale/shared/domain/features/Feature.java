package com.utp.quesale.shared.domain.features;

import java.util.Locale;

public enum Feature {
    MOMENTS,
    GAMES,
    MARKETPLACE,
    CONFESSIONS,
    CHAT_EXTRAS;

    public String key() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
