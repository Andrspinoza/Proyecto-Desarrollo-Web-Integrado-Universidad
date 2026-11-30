package com.utp.quesale.subscriptions.application;

import com.utp.quesale.subscriptions.domain.exceptions.PaymentDeclinedException;
import com.utp.quesale.subscriptions.domain.services.PaymentGateway;
import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;

import java.util.ArrayList;
import java.util.List;

public class FakePaymentGateway implements PaymentGateway {
    private final boolean enabled;
    private final List<ChargeRequest> charges = new ArrayList<>();
    private String declineMessage;

    public FakePaymentGateway(boolean enabled) {
        this.enabled = enabled;
    }

    public void declineWith(String message) {
        this.declineMessage = message;
    }

    public List<ChargeRequest> charges() {
        return charges;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public String charge(ChargeRequest request) {
        if (declineMessage != null) throw new PaymentDeclinedException(declineMessage);
        charges.add(request);
        return "chr_test_" + charges.size();
    }
}
