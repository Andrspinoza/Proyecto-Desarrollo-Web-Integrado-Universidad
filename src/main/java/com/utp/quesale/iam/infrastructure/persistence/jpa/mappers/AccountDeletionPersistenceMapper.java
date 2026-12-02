package com.utp.quesale.iam.infrastructure.persistence.jpa.mappers;

import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.AccountDeletionJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class AccountDeletionPersistenceMapper {

    public AccountDeletion toDomain(AccountDeletionJpaEntity entity) {
        return new AccountDeletion(
                entity.getId(),
                entity.getStudent().getId(),
                entity.getRequestedAt(),
                entity.getScheduledFor(),
                AccountDeletion.Status.valueOf(entity.getStatus()),
                entity.getCodeHash(),
                entity.getCodeExpiresAt(),
                entity.getFailedAttempts(),
                entity.getClosedAt()
        );
    }

    public AccountDeletionJpaEntity toEntity(AccountDeletion deletion, StudentJpaEntity student) {
        AccountDeletionJpaEntity entity = new AccountDeletionJpaEntity();
        entity.setId(deletion.getId());
        entity.setStudent(student);
        entity.setRequestedAt(deletion.getRequestedAt());
        entity.setScheduledFor(deletion.getScheduledFor());
        entity.setStatus(deletion.getStatus().name());
        entity.setCodeHash(deletion.getCodeHash());
        entity.setCodeExpiresAt(deletion.getCodeExpiresAt());
        entity.setFailedAttempts(deletion.getFailedAttempts());
        entity.setClosedAt(deletion.getClosedAt());
        return entity;
    }
}
