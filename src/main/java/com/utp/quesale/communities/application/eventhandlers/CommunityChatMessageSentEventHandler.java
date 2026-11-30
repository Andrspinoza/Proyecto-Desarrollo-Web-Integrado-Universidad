package com.utp.quesale.communities.application.eventhandlers;

import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.domain.events.CommunityChatMessageSentEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class CommunityChatMessageSentEventHandler {

    static final String DESTINATION = "/queue/communities";

    private final SimpMessagingTemplate messagingTemplate;

    public CommunityChatMessageSentEventHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void on(CommunityChatMessageSentEvent event) {
        CommunityChatMessageDto payload = new CommunityChatMessageDto(event.messageId(), event.communityId(),
                event.authorId(), event.content(), event.sentAt());
        event.recipientIds().forEach(recipient ->
                messagingTemplate.convertAndSendToUser(String.valueOf(recipient), DESTINATION, payload));
    }
}
