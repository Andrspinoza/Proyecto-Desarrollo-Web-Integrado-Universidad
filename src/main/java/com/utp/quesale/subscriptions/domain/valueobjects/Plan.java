package com.utp.quesale.subscriptions.domain.valueobjects;

import java.math.BigDecimal;

public enum Plan {
    FREE(new BigDecimal("0.00"), 5, 3, 1, false),
    CAMPUS(new BigDecimal("9.90"), -1, -1, -1, true),
    CAMPUS_PRO(new BigDecimal("19.90"), -1, -1, -1, true);

    public static final int UNLIMITED = -1;

    private final BigDecimal monthlyPrice;
    private final int dailyConnectionRequests;
    private final int dailyMeetupRequests;
    private final int activeOrganizedMeetups;
    private final boolean seesWhoLikesYou;

    Plan(BigDecimal monthlyPrice, int dailyConnectionRequests, int dailyMeetupRequests,
         int activeOrganizedMeetups, boolean seesWhoLikesYou) {
        this.monthlyPrice = monthlyPrice;
        this.dailyConnectionRequests = dailyConnectionRequests;
        this.dailyMeetupRequests = dailyMeetupRequests;
        this.activeOrganizedMeetups = activeOrganizedMeetups;
        this.seesWhoLikesYou = seesWhoLikesYou;
    }

    public boolean isPaid() { return this != FREE; }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public int getDailyConnectionRequests() { return dailyConnectionRequests; }
    public int getDailyMeetupRequests() { return dailyMeetupRequests; }
    public int getActiveOrganizedMeetups() { return activeOrganizedMeetups; }
    public boolean seesWhoLikesYou() { return seesWhoLikesYou; }
}
