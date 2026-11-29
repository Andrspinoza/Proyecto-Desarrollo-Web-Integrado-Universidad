package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.Subscription;
import com.utp.quesale.subscriptions.domain.repositories.SubscriptionRepository;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers.SubscriptionPersistenceMapper;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.repositories.SubscriptionJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class SubscriptionRepositoryAdapter implements SubscriptionRepository {
    private final SubscriptionJpaRepository repository;
    private final SubscriptionPersistenceMapper mapper;
    private final EntityManager entityManager;

    public SubscriptionRepositoryAdapter(SubscriptionJpaRepository repository, SubscriptionPersistenceMapper mapper,
                                         EntityManager entityManager) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    public Subscription save(Subscription subscription) {
        StudentJpaEntity student = entityManager.getReference(StudentJpaEntity.class, subscription.getStudentId());
        return mapper.toDomain(repository.save(mapper.toEntity(subscription, student)));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Subscription> findLatestByStudentId(Long studentId) {
        return repository.findFirstByStudent_IdOrderByStartedAtDescIdDesc(studentId).map(mapper::toDomain);
    }
}
