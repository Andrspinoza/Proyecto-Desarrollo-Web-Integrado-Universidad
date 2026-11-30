package com.utp.quesale.profiles.domain.valueobjects;

public enum CampusProximity {
    SAME_CAMPUS(10),
    SAME_ZONE(7),
    SAME_CITY(3),
    NONE(0);

    private final int points;

    CampusProximity(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }
}
