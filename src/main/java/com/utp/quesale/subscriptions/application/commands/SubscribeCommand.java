package com.utp.quesale.subscriptions.application.commands;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

public record SubscribeCommand(Long studentId, Plan plan) {
}
