package com.utp.quesale.games.infrastructure.scheduling;

import com.utp.quesale.games.application.handlers.commands.GameCommandHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class ExpiredTurnsSweeper {
    private final GameCommandHandler handler;

    public ExpiredTurnsSweeper(GameCommandHandler handler) {
        this.handler = handler;
    }

    @Scheduled(initialDelayString = "PT1M", fixedDelayString = "PT30S")
    public void sweep() {
        handler.expireOverdue();
    }
}
