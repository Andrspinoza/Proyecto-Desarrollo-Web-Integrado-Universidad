package com.utp.quesale.subscriptions.domain.valueobjects;

public record RecurringRequest(Long studentId, Plan plan, String cardToken, String email, String firstName,
                               String lastName, String phone, String address, String city) {
    public RecurringRequest {
        if (plan == null || !plan.isPaid()) throw new IllegalArgumentException("A paid plan is required");
        if (cardToken == null || !cardToken.matches("tkn_(test|live)_[A-Za-z0-9]+"))
            throw new IllegalArgumentException("A subscription needs a card token");
        email = required(email, "Email", 5, 50);
        firstName = required(firstName, "First name", 2, 50);
        lastName = required(lastName, "Last name", 2, 50);
        phone = required(phone, "Phone", 6, 15);
        address = required(address, "Address", 5, 100);
        city = required(city, "City", 2, 30);
    }

    private static String required(String value, String field, int min, int max) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.length() < min || trimmed.length() > max)
            throw new IllegalArgumentException("%s must have between %d and %d characters".formatted(field, min, max));
        return trimmed;
    }
}
