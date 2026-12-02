package com.utp.quesale.chatextras.infrastructure.websocket;

import com.utp.quesale.chatextras.application.dtos.ChatExtraEvent;
import com.utp.quesale.chatextras.application.services.ChatExtrasNotifier;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class WebSocketChatExtrasNotifier implements ChatExtrasNotifier {
    static final String DESTINATION = "/queue/chat-extras";

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketChatExtrasNotifier(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void notify(Long studentId, ChatExtraEvent event) {
        messagingTemplate.convertAndSendToUser(String.valueOf(studentId), DESTINATION, event);
    }
}
