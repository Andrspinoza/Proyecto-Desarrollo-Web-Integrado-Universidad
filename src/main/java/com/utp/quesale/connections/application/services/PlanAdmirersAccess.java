package com.utp.quesale.connections.application.services;

import com.utp.quesale.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PlanAdmirersAccess implements AdmirersAccess {
    private final SubscriptionsContextFacade subscriptions;
    private final boolean locked;

    public PlanAdmirersAccess(SubscriptionsContextFacade subscriptions,
                              @Value("${app.premium.admirers-locked:true}") boolean locked) {
        this.subscriptions = subscriptions;
        this.locked = locked;
    }

    @Override
    public boolean canSeeAdmirers(Long studentId) {
        return !locked || subscriptions.seesWhoLikesYou(studentId);
    }
}
