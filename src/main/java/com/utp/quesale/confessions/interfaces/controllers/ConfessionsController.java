package com.utp.quesale.confessions.interfaces.controllers;

import com.utp.quesale.confessions.application.commands.PublishConfessionCommand;
import com.utp.quesale.confessions.application.commands.RemoveConfessionCommand;
import com.utp.quesale.confessions.application.commands.ReplyCommand;
import com.utp.quesale.confessions.application.commands.ReportContentCommand;
import com.utp.quesale.confessions.application.dtos.ConfessionDetailDto;
import com.utp.quesale.confessions.application.dtos.ConfessionDto;
import com.utp.quesale.confessions.application.handlers.commands.ConfessionCommandHandler;
import com.utp.quesale.confessions.application.handlers.queries.ConfessionQueryHandler;
import com.utp.quesale.confessions.application.queries.GetConfessionFeedQuery;
import com.utp.quesale.confessions.application.queries.GetConfessionQuery;
import com.utp.quesale.confessions.domain.valueobjects.ReportReason;
import com.utp.quesale.confessions.domain.valueobjects.ReportTarget;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/confessions")
@Tag(name = "Confessions", description = "Muro anonimo por universidad")
public class ConfessionsController {
    private final ConfessionCommandHandler commands;
    private final ConfessionQueryHandler queries;

    public ConfessionsController(ConfessionCommandHandler commands, ConfessionQueryHandler queries) {
        this.commands = commands;
        this.queries = queries;
    }

    public record PublishResource(@NotBlank @Size(max = 500) String text) {
    }

    public record ReplyResource(@NotBlank @Size(max = 300) String text, boolean reveal) {
    }

    public record ReportResource(@NotNull ReportReason reason) {
    }

    @PostMapping
    @Operation(summary = "Publicar una confesion anonima", description = "De 10 a 500 caracteres. Sin enlaces, telefonos, correos ni insultos. Hasta 3 por dia.")
    public ResponseEntity<Void> publish(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                        @Valid @RequestBody PublishResource resource) {
        Long id = commands.publish(new PublishConfessionCommand(studentId, resource.text()));
        return ResponseEntity.created(URI.create("/api/v1/confessions/" + id)).build();
    }

    @GetMapping
    @Operation(summary = "Muro de mi universidad, sin autores")
    public List<ConfessionDto> feed(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return queries.handle(new GetConfessionFeedQuery(studentId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Una confesion con sus respuestas")
    public ConfessionDetailDto get(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        return queries.handle(new GetConfessionQuery(id, studentId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirar mi confesion")
    public void remove(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id) {
        commands.remove(new RemoveConfessionCommand(id, studentId));
    }

    @PostMapping("/{id}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Responder de forma anonima", description = "reveal=true solo lo puede usar el autor de la confesion para mostrar su nombre.")
    public void reply(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id,
                      @Valid @RequestBody ReplyResource resource) {
        commands.reply(new ReplyCommand(id, studentId, resource.text(), resource.reveal()));
    }

    @PostMapping("/{id}/reports")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reportar una confesion", description = "Con dos reportes distintos se oculta.")
    public void reportConfession(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long id,
                                 @Valid @RequestBody ReportResource resource) {
        commands.report(new ReportContentCommand(ReportTarget.CONFESSION, id, studentId, resource.reason()));
    }

    @PostMapping("/replies/{replyId}/reports")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reportar una respuesta", description = "Con dos reportes distintos se oculta.")
    public void reportReply(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId, @PathVariable Long replyId,
                            @Valid @RequestBody ReportResource resource) {
        commands.report(new ReportContentCommand(ReportTarget.REPLY, replyId, studentId, resource.reason()));
    }
}
