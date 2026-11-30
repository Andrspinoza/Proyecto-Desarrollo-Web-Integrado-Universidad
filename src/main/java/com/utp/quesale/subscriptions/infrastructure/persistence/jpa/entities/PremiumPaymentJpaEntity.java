package com.utp.quesale.subscriptions.infrastructure.persistence.jpa.entities;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.subscriptions.domain.valueobjects.Plan;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "premium_payments", indexes = @Index(name = "idx_payment_student", columnList = "student_id"))
public class PremiumPaymentJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_payment_student"))
    private StudentJpaEntity student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Plan plan;

    @Column(name = "amount_cents", nullable = false)
    private Integer amountInCents;

    @Column(name = "charge_id", nullable = false, unique = true, length = 60)
    private String chargeId;

    @Column(name = "paid_at", nullable = false, updatable = false)
    private Instant paidAt;
}
