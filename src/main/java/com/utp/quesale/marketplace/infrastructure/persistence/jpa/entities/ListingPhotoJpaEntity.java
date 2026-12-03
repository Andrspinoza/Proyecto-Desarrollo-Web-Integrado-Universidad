package com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "listing_photos",
        uniqueConstraints = @UniqueConstraint(name = "uk_listing_photo_key", columnNames = "photo_key"),
        indexes = @Index(name = "idx_listing_photo_listing", columnList = "listing_id,position"))
public class ListingPhotoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false, foreignKey = @ForeignKey(name = "fk_listing_photo_listing"))
    private ListingJpaEntity listing;

    @Column(name = "photo_key", nullable = false, length = 36)
    private String photoKey;

    @Column(name = "content_type", nullable = false, length = 20)
    private String contentType;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.LONGVARBINARY)
    @Column(nullable = false, length = 1_048_576)
    private byte[] data;

    @Column(nullable = false)
    private int position;
}
