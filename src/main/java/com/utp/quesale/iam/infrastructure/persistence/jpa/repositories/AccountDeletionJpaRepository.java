package com.utp.quesale.iam.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.AccountDeletionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccountDeletionJpaRepository extends JpaRepository<AccountDeletionJpaEntity, Long> {
    Optional<AccountDeletionJpaEntity> findFirstByStudent_IdAndStatus(Long studentId, String status);

    List<AccountDeletionJpaEntity> findByStatusAndScheduledForLessThanEqual(String status, Instant now);
}
