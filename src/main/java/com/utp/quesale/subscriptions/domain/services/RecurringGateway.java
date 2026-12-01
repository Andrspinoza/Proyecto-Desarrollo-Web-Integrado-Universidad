package com.utp.quesale.subscriptions.domain.services;

import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;

import java.time.Instant;
import java.util.Optional;

public interface RecurringGateway {
    String subscribe(RecurringRequest request);

    void cancel(String recurringId);

    State state(String recurringId);

    record State(boolean known, Optional<Instant> nextBilling) {
        public static State unknown() {
            return new State(false, Optional.empty());
        }
    }
}
