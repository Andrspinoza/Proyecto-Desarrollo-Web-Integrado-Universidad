package com.utp.quesale.messaging.application.commands;

public record DeleteMessageCommand(Long requesterId, Long messageId) {
}
