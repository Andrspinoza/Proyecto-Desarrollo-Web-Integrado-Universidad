package com.utp.quesale.profiles.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.profiles.domain.repositories.StudentGalleryRepository;
import com.utp.quesale.profiles.domain.valueobjects.StudentPhoto;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentGalleryPhotoJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.repositories.StudentGalleryPhotoJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class StudentGalleryRepositoryAdapter implements StudentGalleryRepository {
    private final StudentGalleryPhotoJpaRepository repository;
    private final EntityManager entityManager;

    public StudentGalleryRepositoryAdapter(StudentGalleryPhotoJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public void add(StudentPhoto photo, int position) {
        StudentGalleryPhotoJpaEntity entity = new StudentGalleryPhotoJpaEntity();
        entity.setStudent(entityManager.getReference(StudentJpaEntity.class, photo.studentId()));
        entity.setPhotoKey(photo.key());
        entity.setContentType(photo.contentType());
        entity.setData(photo.data());
        entity.setPosition(position);
        entity.setCreatedAt(Instant.now());
        repository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStudentId(Long studentId) {
        return repository.countByStudent_Id(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> keysOf(Long studentId) {
        return repository.findKeys(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<StudentPhoto> findByKey(String key) {
        return repository.findByPhotoKey(key)
                .map(e -> new StudentPhoto(e.getStudent().getId(), e.getPhotoKey(), e.getContentType(), e.getData()));
    }

    @Override
    public boolean delete(Long studentId, String key) {
        return repository.deleteOne(studentId, key) > 0;
    }

    @Override
    public void deleteByStudentId(Long studentId) {
        repository.deleteAllOf(studentId);
    }
}
