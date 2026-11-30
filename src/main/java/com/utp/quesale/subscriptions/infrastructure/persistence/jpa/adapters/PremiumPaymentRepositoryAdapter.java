package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.domain.repositories.PremiumPaymentRepository;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers.PremiumPaymentPersistenceMapper;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.repositories.PremiumPaymentJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public class PremiumPaymentRepositoryAdapter implements PremiumPaymentRepository {
    private final PremiumPaymentJpaRepository repository;
    private final PremiumPaymentPersistenceMapper mapper;
    private final EntityManager entityManager;

    public PremiumPaymentRepositoryAdapter(PremiumPaymentJpaRepository repository, PremiumPaymentPersistenceMapper mapper,
                                           EntityManager entityManager) {
        this.repository = repository;
        this.mapper = mapper;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional
    public PremiumPayment save(PremiumPayment payment) {
        return mapper.toDomain(repository.save(mapper.toEntity(payment,
                entityManager.getReference(StudentJpaEntity.class, payment.getStudentId()))));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PremiumPayment> findByStudentId(Long studentId) {
        return repository.findByStudent_IdOrderByPaidAtDesc(studentId).stream().map(mapper::toDomain).toList();
    }
}
