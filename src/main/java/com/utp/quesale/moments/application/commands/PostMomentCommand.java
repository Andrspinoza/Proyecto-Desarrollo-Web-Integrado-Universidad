package com.utp.quesale.moments.application.commands;

public record PostMomentCommand(Long authorId, String text, byte[] photo) {
}
