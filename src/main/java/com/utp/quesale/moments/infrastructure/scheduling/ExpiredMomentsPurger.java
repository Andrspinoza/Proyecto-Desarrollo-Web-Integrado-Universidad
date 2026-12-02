package com.utp.quesale.moments.infrastructure.scheduling;

import com.utp.quesale.moments.application.handlers.commands.PurgeExpiredMomentsHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class ExpiredMomentsPurger {
    private final PurgeExpiredMomentsHandler handler;

    public ExpiredMomentsPurger(PurgeExpiredMomentsHandler handler) {
        this.handler = handler;
    }

    @Scheduled(initialDelayString = "PT5M", fixedDelayString = "PT1H")
    public void purge() {
        handler.purge();
    }
}
