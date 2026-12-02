package com.utp.quesale.moments.infrastructure.persistence.jpa.entities;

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
@Table(name = "moment_views",
        uniqueConstraints = @UniqueConstraint(name = "uk_moment_view", columnNames = {"moment_id", "viewer_id"}))
public class MomentViewJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "moment_id", nullable = false, foreignKey = @ForeignKey(name = "fk_moment_view_moment"))
    private MomentJpaEntity moment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "viewer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_moment_view_viewer"))
    private StudentJpaEntity viewer;

    @Column(nullable = false)
    private Integer times;

    @Column(name = "last_viewed_at", nullable = false)
    private Instant lastViewedAt;
}
