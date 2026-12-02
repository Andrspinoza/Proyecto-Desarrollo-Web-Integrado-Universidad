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
@Table(name = "moments", indexes = {
        @Index(name = "idx_moment_expires", columnList = "expires_at"),
        @Index(name = "idx_moment_author", columnList = "author_id")})
public class MomentJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_moment_author"))
    private StudentJpaEntity author;

    @Column(length = 280)
    private String text;

    @Column(name = "with_photo", nullable = false)
    private boolean withPhoto;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
}
