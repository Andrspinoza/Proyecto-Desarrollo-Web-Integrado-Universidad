package com.utp.quesale.profiles.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "profile_views",
        uniqueConstraints = @UniqueConstraint(name = "uk_profile_view", columnNames = {"viewer_id", "viewed_id"}),
        indexes = @Index(name = "idx_profile_view_viewed", columnList = "viewed_id"))
public class ProfileVisitJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "viewer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_view_viewer"))
    private StudentJpaEntity viewer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "viewed_id", nullable = false, foreignKey = @ForeignKey(name = "fk_view_viewed"))
    private StudentJpaEntity viewed;

    @Column(nullable = false)
    private Integer times;

    @Column(name = "last_viewed_at", nullable = false)
    private Instant lastViewedAt;
}
