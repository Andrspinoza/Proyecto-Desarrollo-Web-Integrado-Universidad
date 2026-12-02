package com.utp.quesale.iam.infrastructure.scheduling;

import com.utp.quesale.iam.application.commands.CompleteAccountDeletionCommand;
import com.utp.quesale.iam.application.handlers.commands.AccountDeletionCommandHandler;
import com.utp.quesale.iam.application.handlers.queries.GetAccountDeletionStatusQueryHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
public class DueAccountDeletionsJob {
    private static final Logger log = LoggerFactory.getLogger(DueAccountDeletionsJob.class);

    private final GetAccountDeletionStatusQueryHandler queries;
    private final AccountDeletionCommandHandler commands;

    public DueAccountDeletionsJob(GetAccountDeletionStatusQueryHandler queries, AccountDeletionCommandHandler commands) {
        this.queries = queries;
        this.commands = commands;
    }

    @Scheduled(initialDelayString = "PT3M", fixedDelayString = "PT1H")
    public void run() {
        for (Long studentId : queries.dueStudentIds()) {
            try {
                commands.handle(new CompleteAccountDeletionCommand(studentId));
                log.info("Cuenta del estudiante {} eliminada al vencer el plazo", studentId);
            } catch (RuntimeException ex) {
                log.error("No se pudo eliminar la cuenta del estudiante {}: {}", studentId, ex.getMessage());
            }
        }
    }
}
