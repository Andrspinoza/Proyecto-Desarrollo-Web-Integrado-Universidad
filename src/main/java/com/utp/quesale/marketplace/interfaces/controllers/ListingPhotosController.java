package com.utp.quesale.marketplace.interfaces.controllers;

import com.utp.quesale.marketplace.application.handlers.commands.ListingPhotoHandler;
import com.utp.quesale.marketplace.domain.exceptions.ListingPhotoNotFoundException;
import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.Duration;

@RestController
@Tag(name = "Marketplace", description = "Compraventa entre estudiantes de la misma universidad")
public class ListingPhotosController {
    private final ListingPhotoHandler commands;
    private final ListingPhotoRepository photos;

    public ListingPhotosController(ListingPhotoHandler commands, ListingPhotoRepository photos) {
        this.commands = commands;
        this.photos = photos;
    }

    public record PhotoResource(String photoUrl) {}

    @PostMapping(value = "/api/v1/listings/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Agregar una foto a mi publicación")
    public PhotoResource add(@RequestHeader(RequestHeaders.STUDENT_ID) Long sellerId, @PathVariable Long id,
                             @RequestParam("file") MultipartFile file) throws IOException {
        if (file.getSize() > ListingPhoto.MAX_BYTES) throw new IllegalArgumentException("Photo must be at most 1 MB");
        return new PhotoResource("/api/v1/listing-photos/" + commands.add(sellerId, id, file.getBytes()));
    }

    @DeleteMapping("/api/v1/listings/{id}/photos/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Quitar una foto de mi publicación")
    public void remove(@RequestHeader(RequestHeaders.STUDENT_ID) Long sellerId, @PathVariable Long id, @PathVariable String key) {
        commands.remove(sellerId, id, key);
    }

    @GetMapping("/api/v1/listing-photos/{key}")
    @Operation(summary = "Descargar una foto de publicación")
    public ResponseEntity<byte[]> download(@PathVariable String key) {
        ListingPhoto photo = photos.findByKey(key).orElseThrow(ListingPhotoNotFoundException::new);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic().immutable())
                .header("X-Content-Type-Options", "nosniff").body(photo.data());
    }
}
