package com.utp.quesale.profiles.domain.repositories;

import com.utp.quesale.profiles.domain.valueobjects.StudentPhoto;

import java.util.List;
import java.util.Optional;

public interface StudentGalleryRepository {
    void add(StudentPhoto photo, int position);

    long countByStudentId(Long studentId);

    List<String> keysOf(Long studentId);

    Optional<StudentPhoto> findByKey(String key);

    boolean delete(Long studentId, String key);

    void deleteByStudentId(Long studentId);
}
