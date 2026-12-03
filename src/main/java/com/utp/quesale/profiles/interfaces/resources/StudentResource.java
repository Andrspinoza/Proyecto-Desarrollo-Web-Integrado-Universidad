package com.utp.quesale.profiles.interfaces.resources;

import java.time.Instant;
import java.util.List;

public record StudentResource(Long id, String recordId, Long universityId, String email,
                              String firstName, String lastName, Instant createdAt,
                              ProfileResource profile, String photoUrl, List<String> galleryUrls) {
    public StudentResource(Long id, String recordId, Long universityId, String email,
                           String firstName, String lastName, Instant createdAt, ProfileResource profile) {
        this(id, recordId, universityId, email, firstName, lastName, createdAt, profile, null, List.of());
    }

    public StudentResource withPhotoUrl(String photoUrl) {
        return new StudentResource(id, recordId, universityId, email, firstName, lastName, createdAt, profile, photoUrl, galleryUrls);
    }

    public StudentResource withGalleryUrls(List<String> urls) {
        return new StudentResource(id, recordId, universityId, email, firstName, lastName, createdAt, profile, photoUrl, urls);
    }
}
