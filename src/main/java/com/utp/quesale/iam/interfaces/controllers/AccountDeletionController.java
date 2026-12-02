package com.utp.quesale.iam.interfaces.controllers;

import com.utp.quesale.iam.application.commands.CancelAccountDeletionCommand;
import com.utp.quesale.iam.application.commands.ConfirmImmediateDeletionCommand;
import com.utp.quesale.iam.application.commands.IssueImmediateDeletionCodeCommand;
import com.utp.quesale.iam.application.commands.RequestAccountDeletionCommand;
import com.utp.quesale.iam.application.handlers.commands.AccountDeletionCommandHandler;
import com.utp.quesale.iam.application.handlers.queries.GetAccountDeletionStatusQueryHandler;
import com.utp.quesale.iam.application.queries.GetAccountDeletionStatusQuery;
import com.utp.quesale.iam.interfaces.resources.AccountDeletionStatusResource;
import com.utp.quesale.iam.interfaces.resources.ConfirmAccountDeletionResource;
import com.utp.quesale.iam.interfaces.resources.RequestAccountDeletionResource;
import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Account deletion", description = "Eliminar la cuenta con plazo de gracia o de inmediato")
@RestController
@RequestMapping("/api/v1/account/deletion")
public class AccountDeletionController {
    private final AccountDeletionCommandHandler commands;
    private final GetAccountDeletionStatusQueryHandler queries;

    public AccountDeletionController(AccountDeletionCommandHandler commands, GetAccountDeletionStatusQueryHandler queries) {
        this.commands = commands;
        this.queries = queries;
    }

    @Operation(summary = "Estado de la eliminación de la cuenta del estudiante actual")
    @GetMapping
    public AccountDeletionStatusResource status(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        return AccountDeletionStatusResource.from(queries.handle(new GetAccountDeletionStatusQuery(studentId)));
    }

    @Operation(summary = "Pedir la eliminación: desactiva la cuenta y la borra al terminar el plazo")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public AccountDeletionStatusResource request(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                                                 @Valid @RequestBody RequestAccountDeletionResource body) {
        return AccountDeletionStatusResource.from(commands.handle(new RequestAccountDeletionCommand(studentId, body.password())));
    }

    @Operation(summary = "Cancelar la eliminación pendiente")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        commands.handle(new CancelAccountDeletionCommand(studentId));
    }

    @Operation(summary = "Enviar al correo el código para eliminar la cuenta ahora")
    @PostMapping("/code")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void code(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        commands.handle(new IssueImmediateDeletionCodeCommand(studentId));
    }

    @Operation(summary = "Eliminar la cuenta ahora con el código y la palabra ELIMINAR")
    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirm(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                        @Valid @RequestBody ConfirmAccountDeletionResource body) {
        commands.handle(new ConfirmImmediateDeletionCommand(studentId, body.code(), body.confirmationWord()));
    }
}
