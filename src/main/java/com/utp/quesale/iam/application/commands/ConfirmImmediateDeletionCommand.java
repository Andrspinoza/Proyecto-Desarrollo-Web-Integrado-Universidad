package com.utp.quesale.iam.application.commands;

public record ConfirmImmediateDeletionCommand(Long studentId, String code, String confirmationWord) {
}
