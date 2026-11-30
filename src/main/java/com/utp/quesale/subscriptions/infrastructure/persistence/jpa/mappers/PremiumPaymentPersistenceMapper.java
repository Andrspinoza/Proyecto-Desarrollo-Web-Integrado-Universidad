package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.mappers;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;
import com.utp.quesale.subscriptions.infrastructure.persistence.jpa.entities.PremiumPaymentJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PremiumPaymentPersistenceMapper {

    public PremiumPayment toDomain(PremiumPaymentJpaEntity entity) {
        return new PremiumPayment(entity.getId(), entity.getStudent().getId(), entity.getPlan(),
                entity.getAmountInCents(), entity.getChargeId(), entity.getPaidAt());
    }

    public PremiumPaymentJpaEntity toEntity(PremiumPayment payment, StudentJpaEntity student) {
        PremiumPaymentJpaEntity entity = new PremiumPaymentJpaEntity();
        entity.setId(payment.getId());
        entity.setStudent(student);
        entity.setPlan(payment.getPlan());
        entity.setAmountInCents(payment.getAmountInCents());
        entity.setChargeId(payment.getChargeId());
        entity.setPaidAt(payment.getPaidAt());
        return entity;
    }
}
