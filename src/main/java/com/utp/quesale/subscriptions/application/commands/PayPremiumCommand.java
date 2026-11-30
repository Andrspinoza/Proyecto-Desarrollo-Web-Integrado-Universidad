package com.utp.quesale.subscriptions.application.commands;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

public record PayPremiumCommand(Long studentId, Plan plan, String paymentToken, String email) {
}
