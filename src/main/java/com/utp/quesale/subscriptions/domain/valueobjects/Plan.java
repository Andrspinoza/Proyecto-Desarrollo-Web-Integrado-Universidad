package com.utp.quesale.subscriptions.domain.valueobjects;

import java.math.BigDecimal;

public enum Plan {
    FREE(new BigDecimal("0.00"), 5, 3, 1, false, false),
    CAMPUS(new BigDecimal("4.90"), -1, -1, -1, true, true),
    CAMPUS_PRO(new BigDecimal("19.90"), -1, -1, -1, true, false);

    public static final int UNLIMITED = -1;

    private final BigDecimal monthlyPrice;
    private final int dailyConnectionRequests;
    private final int dailyMeetupRequests;
    private final int activeOrganizedMeetups;
    private final boolean seesWhoLikesYou;
    private final boolean available;

    Plan(BigDecimal monthlyPrice, int dailyConnectionRequests, int dailyMeetupRequests,
         int activeOrganizedMeetups, boolean seesWhoLikesYou, boolean available) {
        this.monthlyPrice = monthlyPrice;
        this.dailyConnectionRequests = dailyConnectionRequests;
        this.dailyMeetupRequests = dailyMeetupRequests;
        this.activeOrganizedMeetups = activeOrganizedMeetups;
        this.seesWhoLikesYou = seesWhoLikesYou;
        this.available = available;
    }

    public boolean isPaid() { return this != FREE; }
    public boolean isAvailable() { return available; }
    public int priceInCents() { return monthlyPrice.movePointRight(2).intValueExact(); }
    public BigDecimal getMonthlyPrice() { return monthlyPrice; }
    public int getDailyConnectionRequests() { return dailyConnectionRequests; }
    public int getDailyMeetupRequests() { return dailyMeetupRequests; }
    public int getActiveOrganizedMeetups() { return activeOrganizedMeetups; }
    public boolean seesWhoLikesYou() { return seesWhoLikesYou; }
}
