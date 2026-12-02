package com.utp.quesale.profiles.interfaces.acl;

import java.util.Optional;

public interface ProfilesContextFacade {
    boolean existsStudent(Long studentId);

    Optional<Long> studentIdOfAccount(Long accountId);

    Optional<Long> universityOfStudent(Long studentId);

    default Optional<String> firstNameOfStudent(Long studentId) {
        return Optional.empty();
    }

    default Optional<String> photoKeyOfStudent(Long studentId) {
        return Optional.empty();
    }

    default Optional<byte[]> photoOfStudent(Long studentId) {
        return Optional.empty();
    }

    default boolean differentAgeGroups(Long studentId, Long otherStudentId) {
        return false;
    }
}
