package com.utp.quesale.subscriptions.application;

import com.utp.quesale.subscriptions.domain.services.RecurringGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.RecurringRequest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FakeRecurringGateway implements RecurringGateway {
    private final List<RecurringRequest> subscriptions = new ArrayList<>();
    private final List<String> cancelled = new ArrayList<>();
    private State state = State.unknown();

    public List<RecurringRequest> subscriptions() {
        return subscriptions;
    }

    public List<String> cancelled() {
        return cancelled;
    }

    public void billsNextAt(Instant next) {
        state = new State(true, Optional.ofNullable(next));
    }

    @Override
    public String subscribe(RecurringRequest request) {
        subscriptions.add(request);
        return "sxn_test_" + subscriptions.size();
    }

    @Override
    public void cancel(String recurringId) {
        cancelled.add(recurringId);
    }

    @Override
    public State state(String recurringId) {
        return state;
    }
}
