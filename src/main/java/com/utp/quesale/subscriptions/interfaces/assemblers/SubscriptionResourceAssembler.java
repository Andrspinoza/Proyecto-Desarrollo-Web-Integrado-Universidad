package com.utp.quesale.subscriptions.interfaces.assemblers;

import com.utp.quesale.subscriptions.application.dtos.SubscriptionDto;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.interfaces.resources.PlanResource;
import com.utp.quesale.subscriptions.interfaces.resources.SubscriptionResource;

public final class SubscriptionResourceAssembler {
    private SubscriptionResourceAssembler() {
    }

    public static PlanResource toResource(Plan plan) {
        return new PlanResource(plan, plan.getMonthlyPrice(), plan.getDailyConnectionRequests(),
                plan.getDailyMeetupRequests(), plan.getActiveOrganizedMeetups(), plan.seesWhoLikesYou(), plan.isAvailable());
    }

    public static SubscriptionResource toResourceFromDto(SubscriptionDto dto) {
        return new SubscriptionResource(dto.studentId(), toResource(dto.plan()), dto.startedAt(), dto.endsAt(), dto.autoRenew());
    }
}
