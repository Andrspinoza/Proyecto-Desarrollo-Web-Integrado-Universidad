package com.utp.quesale.profiles.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "student_gallery_photos",
        uniqueConstraints = @UniqueConstraint(name = "uk_gallery_photo_key", columnNames = "photo_key"),
        indexes = @Index(name = "idx_gallery_student", columnList = "student_id,position"))
public class StudentGalleryPhotoJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_gallery_photo_student"))
    private StudentJpaEntity student;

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

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
