package com.utp.quesale.suggestions.domain.services;

import com.utp.quesale.suggestions.domain.aggregates.Suggestion;

public interface SuggestionNotifier {
    void notifyTeam(Suggestion suggestion);
}
