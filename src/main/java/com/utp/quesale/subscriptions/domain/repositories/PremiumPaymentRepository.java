package com.utp.quesale.subscriptions.domain.repositories;

import com.utp.quesale.subscriptions.domain.aggregates.PremiumPayment;

import java.util.List;

public interface PremiumPaymentRepository {
    PremiumPayment save(PremiumPayment payment);

    List<PremiumPayment> findByStudentId(Long studentId);
}
