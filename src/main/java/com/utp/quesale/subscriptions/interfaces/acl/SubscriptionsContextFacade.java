package com.utp.quesale.subscriptions.interfaces.acl;

public interface SubscriptionsContextFacade {
    int dailyConnectionRequestLimit(Long studentId);

    int dailyMeetupRequestLimit(Long studentId);

    int activeOrganizedMeetupLimit(Long studentId);

    boolean seesWhoLikesYou(Long studentId);

    boolean deletesMessagesWithoutTrace(Long studentId);
}
