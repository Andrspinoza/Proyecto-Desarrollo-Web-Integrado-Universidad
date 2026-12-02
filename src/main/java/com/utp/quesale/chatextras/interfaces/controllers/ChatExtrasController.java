package com.utp.quesale.chatextras.interfaces.controllers;

import com.utp.quesale.chatextras.application.dtos.ChatMediaDto;
import com.utp.quesale.chatextras.application.dtos.ReactionDto;
import com.utp.quesale.chatextras.application.handlers.ChatExtrasHandler;
import com.utp.quesale.chatextras.domain.aggregates.ChatMedia;
import com.utp.quesale.chatextras.domain.aggregates.ChatReaction;
import com.utp.quesale.chatextras.domain.valueobjects.ReactionTarget;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat-extras")
@Tag(name = "Chat extras", description = "Stickers, notas de voz, fotos de una sola vista y reacciones")
public class ChatExtrasController {
    private final ChatExtrasHandler handler;

    public ChatExtrasController(ChatExtrasHandler handler) {
        this.handler = handler;
    }

    public record StickerResource(@NotNull Long recipientId, @NotBlank String code) {
    }

    public record ReactionResource(@NotNull ReactionTarget target, @NotNull Long targetId, @NotBlank String emoji) {
    }

    @GetMapping("/catalog")
    @Operation(summary = "Stickers y reacciones disponibles")
    public Map<String, List<String>> catalog() {
        return Map.of("stickers", ChatMedia.STICKERS, "reactions", ChatReaction.EMOJIS);
    }

    @PostMapping("/stickers")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar un sticker a una conexion")
    public ChatMediaDto sticker(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @Valid @RequestBody StickerResource resource) {
        return handler.sendSticker(studentId, resource.recipientId(), resource.code());
    }

    @PostMapping(value = "/voice", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar una nota de voz", description = "Audio WebM, Ogg, MP4, WAV o MP3 de hasta 1 MB en `file`.")
    public ChatMediaDto voice(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @RequestParam("recipientId") Long recipientId,
                              @RequestParam("file") MultipartFile file) {
        return handler.sendVoice(studentId, recipientId, bytesOf(file));
    }

    @PostMapping(value = "/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar una foto que se ve una sola vez", description = "JPEG, PNG o WebP de hasta 1 MB en `file`.")
    public ChatMediaDto photo(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @RequestParam("recipientId") Long recipientId,
                              @RequestParam("file") MultipartFile file) {
        return handler.sendPhotoOnce(studentId, recipientId, bytesOf(file));
    }

    @GetMapping("/conversations/{otherId}")
    @Operation(summary = "Stickers, notas de voz y fotos de mi conversacion con alguien")
    public List<ChatMediaDto> conversation(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long otherId) {
        return handler.conversation(studentId, otherId);
    }

    @GetMapping("/media/{id}/audio")
    @Operation(summary = "Escuchar una nota de voz")
    public ResponseEntity<byte[]> audio(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        ChatExtrasHandler.AudioClip clip = handler.listen(id, studentId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(clip.mimeType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff").body(clip.data());
    }

    @PostMapping("/media/{id}/open")
    @Operation(summary = "Abrir una foto de una sola vista", description = "Solo quien la recibe y una sola vez; despues se borra.")
    public ResponseEntity<byte[]> open(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        ChatExtrasHandler.OpenedPhoto photo = handler.openPhoto(id, studentId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(photo.mimeType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff").body(photo.data());
    }

    @PutMapping("/reactions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reaccionar a un mensaje o medio", description = "Una por persona; repetir la misma la quita.")
    public void react(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @Valid @RequestBody ReactionResource resource) {
        handler.react(resource.target(), resource.targetId(), studentId, resource.emoji());
    }

    @GetMapping("/reactions")
    @Operation(summary = "Reacciones de una lista de mensajes o medios")
    public List<ReactionDto> reactions(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                       @RequestParam("target") ReactionTarget target, @RequestParam("ids") List<Long> ids) {
        return handler.reactionsOf(target, ids, studentId);
    }

    private static byte[] bytesOf(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new IllegalArgumentException("The file could not be read");
        }
    }
}
