package com.utp.quesale.communities.application.eventhandlers;

import com.utp.quesale.communities.application.dtos.CommunityChatMessageDto;
import com.utp.quesale.communities.domain.events.CommunityChatMessageSentEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

class CommunityChatMessageSentEventHandlerTest {

    @Test
    @DisplayName("Entrega el mensaje a cada miembro en su cola personal de comunidades")
    void deliversToEveryMember() {
        SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
        Instant now = Instant.parse("2026-11-30T12:00:00Z");

        new CommunityChatMessageSentEventHandler(template)
                .on(new CommunityChatMessageSentEvent(7L, 5L, 10L, "Hola", now, List.of(10L, 11L)));

        CommunityChatMessageDto payload = new CommunityChatMessageDto(7L, 5L, 10L, "Hola", now);
        verify(template).convertAndSendToUser("10", "/queue/communities", payload);
        verify(template).convertAndSendToUser("11", "/queue/communities", payload);
        verifyNoMoreInteractions(template);
    }
}
