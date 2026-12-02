package com.utp.quesale.moments.interfaces.controllers;

import com.utp.quesale.moments.application.commands.DeleteMomentCommand;
import com.utp.quesale.moments.application.commands.PostMomentCommand;
import com.utp.quesale.moments.application.commands.RegisterMomentViewCommand;
import com.utp.quesale.moments.application.handlers.commands.MomentCommandHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentFeedQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentPhotoQueryHandler;
import com.utp.quesale.moments.application.handlers.queries.GetMomentViewersQueryHandler;
import com.utp.quesale.moments.application.queries.GetMomentFeedQuery;
import com.utp.quesale.moments.application.queries.GetMomentPhotoQuery;
import com.utp.quesale.moments.application.queries.GetMomentViewersQuery;
import com.utp.quesale.moments.domain.valueobjects.MomentPhoto;
import com.utp.quesale.moments.interfaces.assemblers.MomentResourceAssembler;
import com.utp.quesale.moments.interfaces.resources.MomentResource;
import com.utp.quesale.moments.interfaces.resources.MomentViewersResource;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.List;

@RestController
@RequestMapping("/api/v1/moments")
@Tag(name = "Moments", description = "Historias de 24 horas")
public class MomentsController {
    private final MomentCommandHandler commands;
    private final GetMomentFeedQueryHandler feed;
    private final GetMomentViewersQueryHandler viewers;
    private final GetMomentPhotoQueryHandler photos;

    public MomentsController(MomentCommandHandler commands, GetMomentFeedQueryHandler feed,
                             GetMomentViewersQueryHandler viewers, GetMomentPhotoQueryHandler photos) {
        this.commands = commands;
        this.feed = feed;
        this.viewers = viewers;
        this.photos = photos;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Publicar un momento de 24 horas",
            description = "Texto de hasta 280 caracteres en `text`, foto JPEG, PNG o WebP de hasta 1 MB en `file`, o ambos.")
    public ResponseEntity<Void> post(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                     @RequestParam(value = "text", required = false) String text,
                                     @RequestParam(value = "file", required = false) MultipartFile file) {
        Long id = commands.post(new PostMomentCommand(studentId, text, bytesOf(file)));
        return ResponseEntity.created(URI.create("/api/v1/moments/" + id)).build();
    }

    @GetMapping
    @Operation(summary = "Momentos activos: primero los míos, luego los de mis conexiones")
    public List<MomentResource> feed(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return feed.handle(new GetMomentFeedQuery(studentId)).stream().map(MomentResourceAssembler::toResource).toList();
    }

    @GetMapping("/{id}/photo")
    @Operation(summary = "Foto de un momento", description = "Solo mientras el momento está activo y sin bloqueo entre ambos.")
    public ResponseEntity<byte[]> photo(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        MomentPhoto photo = photos.handle(new GetMomentPhotoQuery(id, studentId));
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)).cachePrivate())
                .header("X-Content-Type-Options", "nosniff")
                .body(photo.data());
    }

    @PostMapping("/{id}/views")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Registrar que vi un momento")
    public void view(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        commands.registerView(new RegisterMomentViewCommand(id, studentId));
    }

    @GetMapping("/{id}/viewers")
    @Operation(summary = "Quién vio mi momento y cuántas veces")
    public MomentViewersResource viewers(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return MomentResourceAssembler.toResource(viewers.handle(new GetMomentViewersQuery(id, studentId)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Borrar mi momento")
    public void delete(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        commands.delete(new DeleteMomentCommand(id, studentId));
    }

    private static byte[] bytesOf(MultipartFile file) {
        if (file == null || file.isEmpty()) return null;
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("Photo could not be read");
        }
    }
}
