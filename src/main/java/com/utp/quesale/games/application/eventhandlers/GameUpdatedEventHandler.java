package com.utp.quesale.games.application.eventhandlers;

import com.utp.quesale.games.application.assemblers.GameDtoAssembler;
import com.utp.quesale.games.domain.events.GameUpdatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class GameUpdatedEventHandler {
    static final String DESTINATION = "/queue/games";

    private final SimpMessagingTemplate messagingTemplate;

    public GameUpdatedEventHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void on(GameUpdatedEvent event) {
        for (Long playerId : new Long[]{event.playerOneId(), event.playerTwoId()}) {
            messagingTemplate.convertAndSendToUser(String.valueOf(playerId), DESTINATION,
                    GameDtoAssembler.toDto(event, playerId));
        }
    }
}
