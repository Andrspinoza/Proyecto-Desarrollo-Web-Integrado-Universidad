package com.utp.quesale.profiles.application.handlers.commands;

import com.utp.quesale.profiles.application.exceptions.GalleryFullException;
import com.utp.quesale.profiles.application.exceptions.PhotoNotFoundException;
import com.utp.quesale.profiles.application.exceptions.StudentNotFoundException;
import com.utp.quesale.profiles.domain.repositories.StudentGalleryRepository;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import com.utp.quesale.profiles.domain.valueobjects.StudentPhoto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentGalleryCommandHandler {
    public static final int MAX_EXTRA_PHOTOS = 5;

    private final StudentGalleryRepository gallery;
    private final StudentRepository students;

    public StudentGalleryCommandHandler(StudentGalleryRepository gallery, StudentRepository students) {
        this.gallery = gallery;
        this.students = students;
    }

    @Transactional
    public String add(Long studentId, byte[] data) {
        if (!students.existsById(studentId)) throw new StudentNotFoundException(studentId);
        long count = gallery.countByStudentId(studentId);
        if (count >= MAX_EXTRA_PHOTOS) throw new GalleryFullException(MAX_EXTRA_PHOTOS);
        StudentPhoto photo = StudentPhoto.create(studentId, data);
        gallery.add(photo, (int) count);
        return photo.key();
    }

    @Transactional
    public void remove(Long studentId, String key) {
        if (!gallery.delete(studentId, key)) throw new PhotoNotFoundException();
    }

}
