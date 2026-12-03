package com.utp.quesale.complaints.infrastructure.persistence.jpa.entities;

import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "complaints")
public class ComplaintJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 10)
    private DocumentType documentType;

    @Column(name = "document_number", nullable = false, length = 20)
    private String documentNumber;

    @Column(nullable = false, length = 200)
    private String address;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(name = "guardian_name", length = 120)
    private String guardianName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ContractedItem item;

    @Column(name = "amount_cents")
    private Long amountCents;

    @Column(name = "item_description", nullable = false, length = 500)
    private String itemDescription;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ComplaintKind kind;

    @Column(nullable = false, length = 2000)
    private String detail;

    @Column(nullable = false, length = 1000)
    private String request;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
