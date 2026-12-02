package com.utp.quesale.profiles.domain.aggregates;

import com.utp.quesale.profiles.domain.entities.Profile;
import com.utp.quesale.profiles.domain.events.StudentRegisteredEvent;
import com.utp.quesale.profiles.domain.valueobjects.Career;
import com.utp.quesale.profiles.domain.valueobjects.Gender;
import com.utp.quesale.profiles.domain.valueobjects.GenderPreference;
import com.utp.quesale.profiles.domain.valueobjects.StudyCycle;
import com.utp.quesale.profiles.domain.valueobjects.Visibility;
import com.utp.quesale.profiles.domain.valueobjects.FullName;
import com.utp.quesale.profiles.domain.valueobjects.StudentRecordId;
import com.utp.quesale.shared.domain.model.aggregates.AbstractDomainAggregateRoot;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.Locale;

public class Student extends AbstractDomainAggregateRoot<Student> {
    private final Long id;
    private final StudentRecordId recordId;
    private final Long universityId;
    private final String email;
    private final FullName fullName;
    private final Instant createdAt;
    private Profile profile;
    private LocalDate birthDate;

    public Student(Long universityId, String email, FullName fullName) {
        this(null, new StudentRecordId(), universityId, email, fullName, Instant.now());
    }

    public static Student register(Long universityId, String email, FullName fullName, LocalDate birthDate, LocalDate today) {
        Student student = new Student(universityId, email, fullName);
        student.birthDate = validBirthDate(birthDate, today);
        return student;
    }

    public Student(Long id, StudentRecordId recordId, Long universityId,
                   String email, FullName fullName, Instant createdAt) {
        this(id, recordId, universityId, email, fullName, createdAt, null);
    }

    public Student(Long id, StudentRecordId recordId, Long universityId,
                   String email, FullName fullName, Instant createdAt, Profile profile) {
        if (recordId == null) throw new IllegalArgumentException("Student record id is required");
        if (universityId == null || universityId <= 0)
            throw new IllegalArgumentException("University id must be positive");
        if (fullName == null) throw new IllegalArgumentException("Full name is required");
        if (createdAt == null) throw new IllegalArgumentException("Created at is required");
        this.id = id;
        this.recordId = recordId;
        this.universityId = universityId;
        this.email = validEmail(email);
        this.fullName = fullName;
        this.createdAt = createdAt;
        this.profile = profile;
    }

    public Student(Long id, StudentRecordId recordId, Long universityId, String email, FullName fullName,
                   Instant createdAt, Profile profile, LocalDate birthDate) {
        this(id, recordId, universityId, email, fullName, createdAt, profile);
        this.birthDate = birthDate;
    }

    public void markAsRegistered() {
        if (id == null) throw new IllegalStateException("Student must be persisted before it is registered");
        registerDomainEvent(new StudentRegisteredEvent(id, email, fullName.firstName(), Instant.now()));
    }

    public void createProfile(Career career, StudyCycle cycle, String description, Visibility visibility) {
        if (profile != null) throw new IllegalStateException("Student already has a profile");
        profile = new Profile(career, cycle, description, visibility);
    }

    public void updateProfile(Career career, StudyCycle cycle, String description, Visibility visibility) {
        requireProfile().update(career, cycle, description, visibility);
    }

    public void saveProfile(Career career, StudyCycle cycle, String description, Visibility visibility,
                            Gender gender, LocalDate birthDate, String campus,
                            Collection<Long> interestIds, Collection<Long> skillIds, LocalDate today) {
        if (profile == null) createProfile(career, cycle, description, visibility);
        else updateProfile(career, cycle, description, visibility);
        profile.updateDetails(gender, this.birthDate != null ? this.birthDate : birthDate, campus, today);
        profile.replaceInterests(interestIds);
        profile.replaceSkills(skillIds);
    }

    public void changeInterestedIn(GenderPreference preference) { requireProfile().changeInterestedIn(preference); }

    public void addInterest(Long interestId) { requireProfile().addInterest(interestId); }
    public void removeInterest(Long interestId) { requireProfile().removeInterest(interestId); }
    public void addSkill(Long skillId) { requireProfile().addSkill(skillId); }
    public void removeSkill(Long skillId) { requireProfile().removeSkill(skillId); }

    public boolean isVisibleTo(Long viewerStudentId, boolean connected) {
        if (profile == null) return false;
        return profile.getVisibility() == Visibility.PUBLIC
                || (id != null && id.equals(viewerStudentId)) || connected;
    }

    public void completeBirthDate(LocalDate value, LocalDate today) {
        if (birthDate != null) throw new IllegalStateException("Birth date cannot be changed");
        birthDate = validBirthDate(value, today);
    }

    public LocalDate effectiveBirthDate() {
        if (birthDate != null) return birthDate;
        return profile == null ? null : profile.getBirthDate();
    }

    public boolean isMinorOn(LocalDate today) {
        LocalDate birth = effectiveBirthDate();
        return birth == null || Period.between(birth, today).getYears() < Profile.ADULT_AGE;
    }

    public boolean sameAgeGroupAs(Student other, LocalDate today) {
        return isMinorOn(today) == other.isMinorOn(today);
    }

    private Profile requireProfile() {
        if (profile == null) throw new IllegalStateException("Student has no profile");
        return profile;
    }

    private static LocalDate validBirthDate(LocalDate value, LocalDate today) {
        if (value == null) throw new IllegalArgumentException("Birth date is required");
        if (!value.isBefore(today)) throw new IllegalArgumentException("Birth date must be in the past");
        int age = Period.between(value, today).getYears();
        if (age < Profile.MINIMUM_AGE || age > 100)
            throw new IllegalArgumentException("Age must be between " + Profile.MINIMUM_AGE + " and 100");
        return value;
    }

    private static String validEmail(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Email is required");
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Email format is invalid");
        return normalized;
    }

    public Long getId() { return id; }
    public StudentRecordId getRecordId() { return recordId; }
    public Long getUniversityId() { return universityId; }
    public String getEmail() { return email; }
    public FullName getFullName() { return fullName; }
    public Instant getCreatedAt() { return createdAt; }
    public Profile getProfile() { return profile; }
    public LocalDate getBirthDate() { return birthDate; }
}
