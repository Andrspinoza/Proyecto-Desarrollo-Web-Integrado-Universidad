package com.utp.quesale.confessions.application.commands;

public record ReplyCommand(Long confessionId, Long authorId, String text, boolean reveal) {
}
