package com.utp.quesale.academics.application.services;

import com.utp.quesale.academics.domain.aggregates.CatalogEntry;
import com.utp.quesale.academics.domain.exceptions.AcademicNotFoundException;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.CourseRepository;
import com.utp.quesale.academics.domain.repositories.AcademicRepositories.ProfessorRepository;
import com.utp.quesale.moderation.interfaces.acl.ModerationContextFacade;
import com.utp.quesale.profiles.interfaces.acl.ProfilesContextFacade;
import com.utp.quesale.shared.domain.features.Feature;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.springframework.stereotype.Service;

@Service
public class AcademicAccess {
    private final CourseRepository courses;
    private final ProfessorRepository professors;
    private final ProfilesContextFacade profiles;
    private final ModerationContextFacade moderation;
    private final FeatureFlags features;

    public AcademicAccess(CourseRepository courses, ProfessorRepository professors, ProfilesContextFacade profiles,
                          ModerationContextFacade moderation, FeatureFlags features) {
        this.courses = courses;
        this.professors = professors;
        this.profiles = profiles;
        this.moderation = moderation;
        this.features = features;
    }

    public Long universityOf(Long studentId) {
        features.require(Feature.ACADEMICS);
        return profiles.universityOfStudent(studentId).orElseThrow(() -> new AcademicNotFoundException("Student not found: " + studentId));
    }

    public CatalogEntry course(Long courseId, Long universityId) {
        return courses.findById(courseId).filter(c -> c.getUniversityId().equals(universityId))
                .orElseThrow(() -> new AcademicNotFoundException("Course not found: " + courseId));
    }

    public CatalogEntry professor(Long professorId, Long universityId) {
        return professors.findById(professorId).filter(p -> p.getUniversityId().equals(universityId))
                .orElseThrow(() -> new AcademicNotFoundException("Professor not found: " + professorId));
    }

    public boolean hiddenBetween(Long viewerId, Long authorId) {
        return !viewerId.equals(authorId) && moderation.isBlocked(viewerId, authorId);
    }
}
