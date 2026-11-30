package com.utp.quesale.subscriptions.interfaces.resources;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

import java.math.BigDecimal;

public record PlanResource(Plan plan, BigDecimal monthlyPrice, int dailyConnectionRequests, int dailyMeetupRequests,
                           int activeOrganizedMeetups, boolean seesWhoLikesYou, boolean available) {
}
