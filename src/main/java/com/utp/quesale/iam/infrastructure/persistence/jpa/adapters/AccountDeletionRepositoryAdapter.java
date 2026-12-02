package com.utp.quesale.iam.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.iam.domain.aggregates.AccountDeletion;
import com.utp.quesale.iam.domain.repositories.AccountDeletionRepository;
import com.utp.quesale.iam.infrastructure.persistence.jpa.mappers.AccountDeletionPersistenceMapper;
import com.utp.quesale.iam.infrastructure.persistence.jpa.repositories.AccountDeletionJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class AccountDeletionRepositoryAdapter implements AccountDeletionRepository {
    private static final String PENDING = AccountDeletion.Status.PENDING.name();

    private final AccountDeletionJpaRepository repository;
    private final AccountDeletionPersistenceMapper mapper;
    private final EntityManager entityManager;

    public AccountDeletionRepositoryAdapter(AccountDeletionJpaRepository repository,
                                            AccountDeletionPersistenceMapper mapper,
                                            EntityManager entityManager) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public AccountDeletion save(AccountDeletion deletion) {
        StudentJpaEntity student = entityManager.getReference(StudentJpaEntity.class, deletion.getStudentId());
        return mapper.toDomain(repository.save(mapper.toEntity(deletion, student)));
    }

    @Override
    public Optional<AccountDeletion> findPendingByStudentId(Long studentId) {
        return repository.findFirstByStudent_IdAndStatus(studentId, PENDING).map(mapper::toDomain);
    }

    @Override
    public List<AccountDeletion> findDue(Instant now) {
        return repository.findByStatusAndScheduledForLessThanEqual(PENDING, now).stream().map(mapper::toDomain).toList();
    }
}
