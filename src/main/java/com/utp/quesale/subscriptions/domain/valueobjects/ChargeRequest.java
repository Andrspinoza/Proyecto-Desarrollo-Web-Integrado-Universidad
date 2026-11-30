package com.utp.quesale.subscriptions.domain.valueobjects;

public record ChargeRequest(int amountInCents, String currency, String email, String sourceToken,
                            String description, Long studentId) {
    public ChargeRequest {
        if (amountInCents <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (currency == null || currency.isBlank()) throw new IllegalArgumentException("Currency is required");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required");
        if (sourceToken == null || !sourceToken.matches("(tkn|ype)_(test|live)_[A-Za-z0-9]+"))
            throw new IllegalArgumentException("A valid payment token is required");
    }
}
