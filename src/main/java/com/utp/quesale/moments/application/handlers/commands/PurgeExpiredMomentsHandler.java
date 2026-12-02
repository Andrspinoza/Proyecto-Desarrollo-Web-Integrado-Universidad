package com.utp.quesale.moments.application.handlers.commands;

import com.utp.quesale.moments.domain.repositories.MomentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
public class PurgeExpiredMomentsHandler {
    private final MomentRepository moments;
    private final Clock clock;

    public PurgeExpiredMomentsHandler(MomentRepository moments, Clock clock) {
        this.moments = moments;
        this.clock = clock;
    }

    @Transactional
    public int purge() {
        return moments.deleteExpired(clock.instant());
    }
}
