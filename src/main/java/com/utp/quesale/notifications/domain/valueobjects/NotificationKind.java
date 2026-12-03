package com.utp.quesale.notifications.domain.valueobjects;

public enum NotificationKind {
    CONNECTION_REQUEST(false, false),
    MATCH(false, false),
    MESSAGE(true, false),
    MEETUP_INVITATION(false, false),
    MEETUP_REQUEST(false, false),
    CONFESSION_REPLY(true, true),
    GAME_TURN(true, false),
    PROFILE_VIEW(true, true);

    private final boolean groups;
    private final boolean hidesActor;

    NotificationKind(boolean groups, boolean hidesActor) {
        this.groups = groups;
        this.hidesActor = hidesActor;
    }

    public boolean groups() {
        return groups;
    }

    public boolean hidesActor() {
        return hidesActor;
    }
}
