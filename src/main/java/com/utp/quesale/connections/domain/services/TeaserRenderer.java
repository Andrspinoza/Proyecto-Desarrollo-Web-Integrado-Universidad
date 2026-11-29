package com.utp.quesale.connections.domain.services;

import java.util.Optional;

public interface TeaserRenderer {
    Optional<byte[]> render(byte[] photo);
}
