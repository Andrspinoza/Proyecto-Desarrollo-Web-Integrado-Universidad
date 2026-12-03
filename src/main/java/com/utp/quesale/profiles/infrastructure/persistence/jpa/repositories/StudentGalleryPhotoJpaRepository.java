package com.utp.quesale.profiles.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentGalleryPhotoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentGalleryPhotoJpaRepository extends JpaRepository<StudentGalleryPhotoJpaEntity, Long> {
    long countByStudent_Id(Long studentId);

    @Query("select g.photoKey from StudentGalleryPhotoJpaEntity g where g.student.id = :student order by g.position, g.id")
    List<String> findKeys(@Param("student") Long studentId);

    Optional<StudentGalleryPhotoJpaEntity> findByPhotoKey(String photoKey);

    @Modifying
    @Query("delete from StudentGalleryPhotoJpaEntity g where g.student.id = :student and g.photoKey = :key")
    int deleteOne(@Param("student") Long studentId, @Param("key") String key);

    @Modifying
    @Query("delete from StudentGalleryPhotoJpaEntity g where g.student.id = :student")
    int deleteAllOf(@Param("student") Long studentId);
}
