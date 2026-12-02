package com.utp.quesale.iam.domain.repositories;

import com.utp.quesale.iam.domain.aggregates.AccountDeletion;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccountDeletionRepository {
    AccountDeletion save(AccountDeletion deletion);

    Optional<AccountDeletion> findPendingByStudentId(Long studentId);

    List<AccountDeletion> findDue(Instant now);
}
