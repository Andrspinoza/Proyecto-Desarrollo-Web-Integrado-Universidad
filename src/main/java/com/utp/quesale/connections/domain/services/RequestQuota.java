package com.utp.quesale.connections.domain.services;

import com.utp.quesale.connections.domain.exceptions.RequestQuotaExceededException;

import java.time.Duration;

public final class RequestQuota {
    public static final int SAME_UNIVERSITY = 5;
    public static final int OTHER_UNIVERSITY = 2;
    public static final Duration WINDOW = Duration.ofHours(48);

    private RequestQuota() {
    }

    public static void check(boolean sameUniversity, long sentToSameUniversity, long sentToOtherUniversities) {
        if (sameUniversity && sentToSameUniversity >= SAME_UNIVERSITY)
            throw new RequestQuotaExceededException("The free plan allows " + SAME_UNIVERSITY + " requests to your university every 48 hours");
        if (!sameUniversity && sentToOtherUniversities >= OTHER_UNIVERSITY)
            throw new RequestQuotaExceededException("The free plan allows " + OTHER_UNIVERSITY + " requests to other universities every 48 hours");
    }
}
