package com.utp.quesale.complaints.domain;

import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest {
    private static final Instant NOW = Instant.parse("2026-12-03T15:00:00Z");

    static Complaint valid(Long id, DocumentType type, String number) {
        return new Complaint(id, "Ana Pérez", type, number, "Av. Siempre Viva 123, Lima", "987654321", "Ana@Correo.pe", null,
                ContractedItem.SERVICE, 490L, "Plan Campus de 30 días", ComplaintKind.CLAIM,
                "Pagué el plan y no se activó en mi cuenta.", "Que activen el plan o devuelvan el pago.", NOW);
    }

    @Test
    @DisplayName("La hoja guarda los datos limpios y su código lleva el año y el número correlativo")
    void filesComplaint() {
        Complaint complaint = valid(7L, DocumentType.DNI, "12345678");
        assertEquals("ana@correo.pe", complaint.getEmail());
        assertEquals("LR-2026-000007", complaint.code());
        assertThrows(IllegalStateException.class, () -> valid(null, DocumentType.DNI, "12345678").code());
    }

    @Test
    @DisplayName("Rechaza DNI sin 8 dígitos, correo inválido y detalle vacío")
    void rejectsInvalidData() {
        assertThrows(IllegalArgumentException.class, () -> valid(1L, DocumentType.DNI, "1234"));
        assertDoesNotThrow(() -> valid(1L, DocumentType.CE, "001234567"));
        assertThrows(IllegalArgumentException.class, () -> Complaint.file("Ana Pérez", DocumentType.DNI, "12345678", "Av. Lima 123",
                "987654321", "no-es-correo", null, ContractedItem.SERVICE, null, "Plan", ComplaintKind.GRIEVANCE,
                "Me atendieron mal por correo.", "Una disculpa.", NOW));
        assertThrows(IllegalArgumentException.class, () -> Complaint.file("Ana Pérez", DocumentType.DNI, "12345678", "Av. Lima 123",
                "987654321", "ana@correo.pe", null, ContractedItem.SERVICE, null, "Plan", ComplaintKind.GRIEVANCE,
                " ", "Una disculpa.", NOW));
    }
}
