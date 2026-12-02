package com.utp.quesale.iam.application.handlers.queries;

import com.utp.quesale.iam.application.dtos.AccountDeletionStatusDto;
import com.utp.quesale.iam.application.queries.GetAccountDeletionStatusQuery;
import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.domain.repositories.AccountDeletionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class GetAccountDeletionStatusQueryHandler {
    private final AccountDeletionRepository repository;
    private final Clock clock;

    public GetAccountDeletionStatusQueryHandler(AccountDeletionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public AccountDeletionStatusDto handle(GetAccountDeletionStatusQuery query) {
        return repository.findPendingByStudentId(query.studentId())
                .map(deletion -> new AccountDeletionStatusDto(true, deletion.getScheduledFor()))
                .orElseGet(() -> new AccountDeletionStatusDto(false, null));
    }

    public List<Long> dueStudentIds() {
        return repository.findDue(clock.instant()).stream().map(AccountDeletion::getStudentId).toList();
    }
}
