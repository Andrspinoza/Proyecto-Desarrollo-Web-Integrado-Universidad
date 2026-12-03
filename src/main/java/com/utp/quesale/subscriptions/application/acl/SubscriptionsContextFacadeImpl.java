package com.utp.quesale.subscriptions.application.acl;

import com.utp.quesale.subscriptions.application.handlers.queries.GetMySubscriptionQueryHandler;
import com.utp.quesale.subscriptions.application.queries.GetMySubscriptionQuery;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;

@Service
public class SubscriptionsContextFacadeImpl implements SubscriptionsContextFacade {
    private final GetMySubscriptionQueryHandler subscriptions;

    public SubscriptionsContextFacadeImpl(GetMySubscriptionQueryHandler subscriptions) {
        this.subscriptions = subscriptions;
    }

    @Override
    public int dailyConnectionRequestLimit(Long studentId) {
        return planOf(studentId).getDailyConnectionRequests();
    }

    @Override
    public int dailyMeetupRequestLimit(Long studentId) {
        return planOf(studentId).getDailyMeetupRequests();
    }

    @Override
    public int activeOrganizedMeetupLimit(Long studentId) {
        return planOf(studentId).getActiveOrganizedMeetups();
    }

    @Override
    public boolean seesWhoLikesYou(Long studentId) {
        return planOf(studentId).seesWhoLikesYou();
    }

    @Override
    public boolean deletesMessagesWithoutTrace(Long studentId) {
        return planOf(studentId).isPaid();
    }

    private Plan planOf(Long studentId) {
        if (studentId == null || studentId <= 0) return Plan.FREE;
        return subscriptions.handle(new GetMySubscriptionQuery(studentId)).plan();
    }
}
