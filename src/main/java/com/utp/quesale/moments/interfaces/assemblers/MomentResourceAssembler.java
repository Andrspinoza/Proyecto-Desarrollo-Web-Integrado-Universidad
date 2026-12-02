package com.utp.quesale.moments.interfaces.assemblers;

import com.utp.quesale.moments.application.dtos.MomentDto;
import com.utp.quesale.moments.application.dtos.MomentViewersDto;
import com.utp.quesale.moments.interfaces.resources.MomentResource;
import com.utp.quesale.moments.interfaces.resources.MomentViewersResource;

public final class MomentResourceAssembler {
    public static final String PHOTOS_PATH = "/api/v1/photos/";
    public static final String MOMENTS_PATH = "/api/v1/moments/";

    private MomentResourceAssembler() {
    }

    public static MomentResource toResource(MomentDto dto) {
        return new MomentResource(dto.id(), dto.authorId(), dto.authorName(), photoUrl(dto.authorPhotoKey()),
                dto.text(), dto.hasPhoto() ? MOMENTS_PATH + dto.id() + "/photo" : null, dto.createdAt(),
                dto.expiresAt(), dto.mine(), dto.fromConnection(), dto.seenByMe());
    }

    public static MomentViewersResource toResource(MomentViewersDto dto) {
        return new MomentViewersResource(dto.people(), dto.total(), dto.viewers().stream()
                .map(viewer -> new MomentViewersResource.Viewer(viewer.studentId(), viewer.name(),
                        photoUrl(viewer.photoKey()), viewer.times(), viewer.lastViewedAt()))
                .toList());
    }

    private static String photoUrl(String key) {
        return key == null ? null : PHOTOS_PATH + key;
    }
}
