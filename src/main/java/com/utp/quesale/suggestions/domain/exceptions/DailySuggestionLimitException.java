package com.utp.quesale.suggestions.domain.exceptions;

import com.utp.quesale.shared.domain.exceptions.BusinessRuleViolationException;

public class DailySuggestionLimitException extends BusinessRuleViolationException {
    public DailySuggestionLimitException(int limit) {
        super("You can send at most %d suggestions per day".formatted(limit));
    }
}
