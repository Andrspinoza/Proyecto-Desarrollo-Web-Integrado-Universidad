package com.utp.quesale.chatextras.application.services;

import com.utp.quesale.chatextras.application.dtos.ChatExtraEvent;

public interface ChatExtrasNotifier {
    void notify(Long studentId, ChatExtraEvent event);
}
