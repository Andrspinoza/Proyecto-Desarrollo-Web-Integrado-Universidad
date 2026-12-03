package com.utp.quesale.complaints.infrastructure;

import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;
import com.utp.quesale.complaints.infrastructure.persistence.jpa.adapters.ComplaintRepositoryAdapter;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(ComplaintRepositoryAdapter.class)
class ComplaintRepositoryAdapterTest {
    @Autowired
    ComplaintRepositoryAdapter complaints;
    @Autowired
    EntityManager entityManager;

    @Test
    @DisplayName("Guarda la hoja completa y la recupera con su código")
    void savesAndReads() {
        Complaint saved = complaints.save(Complaint.file("Ana Pérez", DocumentType.DNI, "12345678", "Av. Lima 123", "987654321",
                "ana@correo.pe", "Rosa Pérez", ContractedItem.SERVICE, 490L, "Plan Campus", ComplaintKind.GRIEVANCE,
                "Nadie respondió mis correos.", "Que me respondan.", Instant.parse("2026-12-03T15:00:00Z")));
        entityManager.flush();
        entityManager.clear();

        Complaint found = complaints.findById(saved.getId()).orElseThrow();
        assertEquals("Rosa Pérez", found.getGuardianName());
        assertEquals(ComplaintKind.GRIEVANCE, found.getKind());
        assertEquals(490L, found.getAmountCents());
        assertTrue(found.code().startsWith("LR-2026-"));
    }
}
