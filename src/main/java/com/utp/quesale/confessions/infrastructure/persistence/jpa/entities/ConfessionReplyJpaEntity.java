package com.utp.quesale.confessions.infrastructure.persistence.jpa.entities;

import com.utp.quesale.confessions.domain.valueobjects.ContentStatus;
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
@Table(name = "confession_replies", indexes = @Index(name = "idx_reply_confession", columnList = "confession_id"))
public class ConfessionReplyJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "confession_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reply_confession"))
    private ConfessionJpaEntity confession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = @ForeignKey(name = "fk_reply_author"))
    private StudentJpaEntity author;

    @Column(nullable = false, length = 300)
    private String text;

    @Column(nullable = false)
    private boolean revealed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ContentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}
