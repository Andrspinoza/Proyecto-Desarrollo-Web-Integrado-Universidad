package com.utp.quesale.profiles.application.acl;

import com.utp.quesale.profiles.domain.aggregates.Student;
import com.utp.quesale.profiles.domain.repositories.StudentPhotoRepository;
import com.utp.quesale.profiles.domain.repositories.StudentRepository;
import com.utp.quesale.profiles.domain.valueobjects.StudentPhoto;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.List;
import java.util.Optional;

@Service
public class ProfilesContextFacadeImpl implements ProfilesContextFacade {
    private final StudentRepository students;
    private final StudentPhotoRepository photos;

    private final Clock clock = Clock.systemUTC();

    public ProfilesContextFacadeImpl(StudentRepository students, StudentPhotoRepository photos) {
        this.students = students;
        this.photos = photos;
    }

    @Override
    public boolean differentAgeGroups(Long studentId, Long otherStudentId) {
        if (studentId == null || otherStudentId == null) return true;
        LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneId.of("America/Lima"));
        var one = students.findById(studentId);
        var other = students.findById(otherStudentId);
        if (one.isEmpty() || other.isEmpty()) return true;
        return !one.get().sameAgeGroupAs(other.get(), today);
    }

    @Override
    public boolean existsStudent(Long studentId) {
        return studentId != null && studentId > 0 && students.existsById(studentId);
    }

    @Override
    public Optional<Long> studentIdOfAccount(Long accountId) {
        return Optional.empty();
    }

    @Override
    public Optional<Long> universityOfStudent(Long studentId) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        return students.findById(studentId).map(Student::getUniversityId);
    }

    @Override
    public Optional<String> firstNameOfStudent(Long studentId) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        return students.findById(studentId).map(student -> student.getFullName().firstName());
    }

    @Override
    public Optional<String> photoKeyOfStudent(Long studentId) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        return Optional.ofNullable(photos.findKeysByStudentIds(List.of(studentId)).get(studentId));
    }

    @Override
    public Optional<byte[]> photoOfStudent(Long studentId) {
        if (studentId == null || studentId <= 0) return Optional.empty();
        String key = photos.findKeysByStudentIds(List.of(studentId)).get(studentId);
        if (key == null) return Optional.empty();
        return photos.findByKey(key).map(StudentPhoto::data);
    }
}
