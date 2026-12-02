package com.utp.quesale.iam.domain.services;

import java.util.Optional;

public interface AccountCredentials {
    boolean passwordMatches(Long studentId, String rawPassword);

    Optional<String> emailOf(Long studentId);
}
