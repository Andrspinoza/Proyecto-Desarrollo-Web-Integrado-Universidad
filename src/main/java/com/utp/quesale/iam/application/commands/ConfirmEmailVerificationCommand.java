package com.utp.quesale.iam.application.commands;

public record ConfirmEmailVerificationCommand(String email, String code) {
}
