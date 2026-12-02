package com.utp.quesale.moments.infrastructure.persistence.jpa.entities;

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
@Table(name = "moment_photos")
public class MomentPhotoJpaEntity {
    @Id
    @Column(name = "moment_id")
    private Long momentId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "moment_id", foreignKey = @ForeignKey(name = "fk_moment_photo_moment"))
    private MomentJpaEntity moment;

    @Column(name = "content_type", nullable = false, length = 20)
    private String contentType;

    @Basic(fetch = FetchType.LAZY)
    @JdbcTypeCode(SqlTypes.LONGVARBINARY)
    @Column(nullable = false, length = 1_048_576)
    private byte[] data;
}
