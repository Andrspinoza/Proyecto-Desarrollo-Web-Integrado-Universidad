package com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "listings", indexes = {
        @Index(name = "idx_listing_university_status", columnList = "university_id,status"),
        @Index(name = "idx_listing_seller", columnList = "seller_id")})
public class ListingJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false, foreignKey = @ForeignKey(name = "fk_listing_seller"))
    private StudentJpaEntity seller;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "university_id", nullable = false, foreignKey = @ForeignKey(name = "fk_listing_university"))
    private UniversityJpaEntity university;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ListingCategory category;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ListingStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
