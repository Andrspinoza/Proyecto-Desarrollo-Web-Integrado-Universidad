package com.utp.quesale.profiles.domain.valueobjects;

public enum GenderPreference {
    MALE,
    FEMALE,
    EVERYONE;

    public boolean accepts(Gender gender) {
        return switch (this) {
            case EVERYONE -> true;
            case MALE -> gender == Gender.MALE;
            case FEMALE -> gender == Gender.FEMALE;
        };
    }
}
