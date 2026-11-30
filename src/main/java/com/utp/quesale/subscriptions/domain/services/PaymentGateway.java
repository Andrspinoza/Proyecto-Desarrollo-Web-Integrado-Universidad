package com.utp.quesale.subscriptions.domain.services;

import com.utp.quesale.subscriptions.domain.valueobjects.ChargeRequest;

public interface PaymentGateway {
    boolean isEnabled();

    String charge(ChargeRequest request);
}
