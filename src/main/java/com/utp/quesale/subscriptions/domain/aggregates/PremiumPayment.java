package com.utp.quesale.subscriptions.domain.aggregates;

import com.utp.quesale.subscriptions.domain.valueobjects.Plan;

import java.time.Instant;

public class PremiumPayment {
    private final Long id;
    private final Long studentId;
    private final Plan plan;
    private final int amountInCents;
    private final String chargeId;
    private final Instant paidAt;

    public PremiumPayment(Long id, Long studentId, Plan plan, int amountInCents, String chargeId, Instant paidAt) {
        if (studentId == null || studentId <= 0) throw new IllegalArgumentException("Student id must be positive");
        if (plan == null || !plan.isPaid()) throw new IllegalArgumentException("A payment needs a paid plan");
        if (amountInCents <= 0) throw new IllegalArgumentException("Amount must be positive");
        if (chargeId == null || chargeId.isBlank()) throw new IllegalArgumentException("Charge id is required");
        if (paidAt == null) throw new IllegalArgumentException("Paid at is required");
        this.id = id;
        this.studentId = studentId;
        this.plan = plan;
        this.amountInCents = amountInCents;
        this.chargeId = chargeId;
        this.paidAt = paidAt;
    }

    public static PremiumPayment record(Long studentId, Plan plan, String chargeId, Instant paidAt) {
        return new PremiumPayment(null, studentId, plan, plan.priceInCents(), chargeId, paidAt);
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public Plan getPlan() { return plan; }
    public int getAmountInCents() { return amountInCents; }
    public String getChargeId() { return chargeId; }
    public Instant getPaidAt() { return paidAt; }
}
