package com.utp.quesale.iam.infrastructure.security;

import com.utp.quesale.shared.interfaces.rest.RequestHeaders;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Tag(name = "Legal", description = "Aceptación de los términos y la política de privacidad")
@RestController
@RequestMapping("/api/v1/legal/terms")
public class TermsController {
    private final AccountJpaRepository accounts;
    private final String currentVersion;

    public TermsController(AccountJpaRepository accounts,
                           @Value("${app.legal.terms-version:2026-12-02}") String currentVersion) {
        this.accounts = accounts;
        this.currentVersion = currentVersion;
    }

    public record TermsStatus(String currentVersion, String acceptedVersion, Instant acceptedAt, boolean mustAccept) {}

    public record AcceptTerms(@NotBlank @Size(max = 20) String version) {}

    @Operation(summary = "Versión vigente y la que aceptó el estudiante actual")
    @GetMapping
    public TermsStatus status(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId) {
        AccountEntity account = account(studentId);
        return new TermsStatus(currentVersion, account.getTermsVersion(), account.getTermsAcceptedAt(),
                !currentVersion.equals(account.getTermsVersion()));
    }

    @Operation(summary = "Aceptar la versión vigente de los términos y la política de privacidad")
    @PostMapping("/accept")
    @Transactional
    public TermsStatus accept(@RequestHeader(RequestHeaders.STUDENT_ID) Long studentId,
                              @Valid @RequestBody AcceptTerms body) {
        if (!currentVersion.equals(body.version()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Los términos cambiaron; vuelve a leerlos");
        AccountEntity account = account(studentId);
        account.acceptTerms(currentVersion, Instant.now());
        accounts.save(account);
        return status(studentId);
    }

    private AccountEntity account(Long studentId) {
        return accounts.findByStudentId(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));
    }
}
