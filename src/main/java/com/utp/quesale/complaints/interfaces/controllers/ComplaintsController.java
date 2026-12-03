package com.utp.quesale.complaints.interfaces.controllers;

import com.utp.quesale.complaints.application.commands.FileComplaintCommand;
import com.utp.quesale.complaints.application.dtos.ComplaintDto;
import com.utp.quesale.complaints.application.handlers.ComplaintCommandHandler;
import com.utp.quesale.complaints.interfaces.resources.FileComplaintResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/complaints")
@Tag(name = "Complaints", description = "Libro de Reclamaciones virtual")
public class ComplaintsController {
    private final ComplaintCommandHandler handler;

    public ComplaintsController(ComplaintCommandHandler handler) {
        this.handler = handler;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una hoja de reclamación", description = "Público, sin sesión. Envía una copia al correo del consumidor y al buzón del proveedor.")
    public ComplaintDto file(@Valid @RequestBody FileComplaintResource r) {
        return handler.handle(new FileComplaintCommand(r.fullName(), r.documentType(), r.documentNumber(), r.address(), r.phone(),
                r.email(), r.guardianName(), r.item(), r.amountCents(), r.itemDescription(), r.kind(), r.detail(), r.request()));
    }
}
