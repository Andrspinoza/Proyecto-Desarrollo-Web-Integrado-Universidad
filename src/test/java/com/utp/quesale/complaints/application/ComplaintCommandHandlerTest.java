package com.utp.quesale.complaints.application;

import com.utp.quesale.complaints.application.commands.FileComplaintCommand;
import com.utp.quesale.complaints.application.dtos.ComplaintDto;
import com.utp.quesale.complaints.application.handlers.ComplaintCommandHandler;
import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.repositories.ComplaintRepository;
import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintCommandHandlerTest {
    private final Map<Long, Complaint> store = new HashMap<>();
    private final List<String> sent = new ArrayList<>();
    private final ComplaintRepository repository = new ComplaintRepository() {
        public Complaint save(Complaint c) {
            Complaint saved = new Complaint((long) store.size() + 1, c.getFullName(), c.getDocumentType(), c.getDocumentNumber(),
                    c.getAddress(), c.getPhone(), c.getEmail(), c.getGuardianName(), c.getItem(), c.getAmountCents(),
                    c.getItemDescription(), c.getKind(), c.getDetail(), c.getRequest(), c.getCreatedAt());
            store.put(saved.getId(), saved);
            return saved;
        }
        public Optional<Complaint> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    };

    private FileComplaintCommand command() {
        return new FileComplaintCommand("Ana Pérez", DocumentType.DNI, "12345678", "Av. Lima 123", "987654321", "ana@correo.pe",
                null, ContractedItem.SERVICE, 490L, "Plan Campus", ComplaintKind.CLAIM, "No se activó mi plan pagado.", "Activarlo.");
    }

    @Test
    @DisplayName("Registra la hoja, envía las copias y responde con el código y el plazo de 15 días hábiles")
    void filesAndNotifies() {
        ComplaintCommandHandler handler = new ComplaintCommandHandler(repository, c -> sent.add(c.code()),
                Clock.fixed(Instant.parse("2026-12-03T15:00:00Z"), ZoneOffset.UTC));
        ComplaintDto dto = handler.handle(command());
        assertEquals("LR-2026-000001", dto.code());
        assertEquals(15, dto.responseBusinessDays());
        assertEquals(List.of("LR-2026-000001"), sent);
    }

    @Test
    @DisplayName("Si el correo falla, la hoja igual queda registrada")
    void keepsComplaintWhenMailFails() {
        ComplaintCommandHandler handler = new ComplaintCommandHandler(repository, c -> { throw new IllegalStateException("smtp"); },
                Clock.fixed(Instant.parse("2026-12-03T15:00:00Z"), ZoneOffset.UTC));
        assertEquals("LR-2026-000001", handler.handle(command()).code());
        assertEquals(1, store.size());
    }
}
