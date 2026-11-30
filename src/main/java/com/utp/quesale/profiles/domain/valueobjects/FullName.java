package com.utp.quesale.profiles.domain.valueobjects;

import java.util.regex.Pattern;

public record FullName(String firstName, String lastName) {
    private static final int MAX_LENGTH = 60;
    private static final Pattern CAPITALIZED_WORDS = Pattern.compile(
            "\\p{Lu}(\\p{Ll}+|\\p{Ll}*'\\p{Lu}\\p{Ll}+)( \\p{Lu}(\\p{Ll}+|\\p{Ll}*'\\p{Lu}\\p{Ll}+))*");

    public FullName {
        firstName = validPart(firstName, "First name");
        lastName = validPart(lastName, "Last name");
    }

    public static FullName forNewStudent(String firstName, String lastName) {
        FullName name = new FullName(firstName, lastName);
        requireCapitalizedWords(name.firstName(), "First name");
        requireCapitalizedWords(name.lastName(), "Last name");
        return name;
    }

    private static String validPart(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        String trimmed = value.trim();
        if (trimmed.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(field + " must be at most " + MAX_LENGTH + " characters");
        }
        return trimmed;
    }

    private static void requireCapitalizedWords(String value, String field) {
        if (!CAPITALIZED_WORDS.matcher(value).matches()) {
            throw new IllegalArgumentException(field
                    + " must contain only letters and apostrophes, each word starting with an uppercase letter followed by lowercase letters");
        }
    }
}
