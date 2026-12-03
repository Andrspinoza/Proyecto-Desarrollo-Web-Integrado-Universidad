package com.utp.quesale.suggestions.application.commands;

public record SendSuggestionCommand(Long authorId, String text) {
}
