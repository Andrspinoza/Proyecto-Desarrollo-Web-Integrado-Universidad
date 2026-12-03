package com.utp.quesale.messaging.application.eventhandlers;

import com.utp.quesale.messaging.domain.events.MessageDeletedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MessageDeletedEventHandler {

    static final String DESTINATION = "/queue/message-deletions";

    private final SimpMessagingTemplate messagingTemplate;

    public MessageDeletedEventHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void on(MessageDeletedEvent event) {
        Map<String, Object> payload = Map.of("messageId", event.messageId(), "senderId", event.senderId(),
                "recipientId", event.recipientId(), "leavesTrace", event.leavesTrace());
        messagingTemplate.convertAndSendToUser(String.valueOf(event.senderId()), DESTINATION, payload);
        messagingTemplate.convertAndSendToUser(String.valueOf(event.recipientId()), DESTINATION, payload);
    }
}
