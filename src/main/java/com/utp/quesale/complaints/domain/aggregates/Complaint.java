package com.utp.quesale.complaints.domain.aggregates;

import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;

import java.time.Instant;
import java.time.Year;
import java.time.ZoneId;
import java.util.regex.Pattern;

public class Complaint {
    public static final int RESPONSE_BUSINESS_DAYS = 15;
    public static final long MAX_AMOUNT_CENTS = 100_000_000L;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final Long id;
    private final String fullName;
    private final DocumentType documentType;
    private final String documentNumber;
    private final String address;
    private final String phone;
    private final String email;
    private final String guardianName;
    private final ContractedItem item;
    private final Long amountCents;
    private final String itemDescription;
    private final ComplaintKind kind;
    private final String detail;
    private final String request;
    private final Instant createdAt;

    public Complaint(Long id, String fullName, DocumentType documentType, String documentNumber, String address, String phone,
                     String email, String guardianName, ContractedItem item, Long amountCents, String itemDescription,
                     ComplaintKind kind, String detail, String request, Instant createdAt) {
        this.id = id;
        this.fullName = required(fullName, "full name", 3, 120);
        if (documentType == null) throw new IllegalArgumentException("Document type is required");
        this.documentType = documentType;
        this.documentNumber = required(documentNumber, "document number", 6, 20);
        if (documentType == DocumentType.DNI && !this.documentNumber.matches("\\d{8}"))
            throw new IllegalArgumentException("The DNI has 8 digits");
        this.address = required(address, "address", 5, 200);
        this.phone = required(phone, "phone", 6, 20);
        this.email = required(email, "email", 5, 120).toLowerCase();
        if (!EMAIL.matcher(this.email).matches()) throw new IllegalArgumentException("The email is not valid");
        this.guardianName = optional(guardianName, 120);
        if (item == null) throw new IllegalArgumentException("The contracted item is required");
        this.item = item;
        if (amountCents != null && (amountCents < 0 || amountCents > MAX_AMOUNT_CENTS))
            throw new IllegalArgumentException("The amount is out of range");
        this.amountCents = amountCents;
        this.itemDescription = required(itemDescription, "item description", 3, 500);
        if (kind == null) throw new IllegalArgumentException("The kind is required");
        this.kind = kind;
        this.detail = required(detail, "detail", 10, 2000);
        this.request = required(request, "request", 5, 1000);
        if (createdAt == null) throw new IllegalArgumentException("The date is required");
        this.createdAt = createdAt;
    }

    public static Complaint file(String fullName, DocumentType documentType, String documentNumber, String address, String phone,
                                 String email, String guardianName, ContractedItem item, Long amountCents, String itemDescription,
                                 ComplaintKind kind, String detail, String request, Instant now) {
        return new Complaint(null, fullName, documentType, documentNumber, address, phone, email, guardianName, item, amountCents,
                itemDescription, kind, detail, request, now);
    }

    public String code() {
        if (id == null) throw new IllegalStateException("The complaint must be saved before it has a code");
        return "LR-%d-%06d".formatted(Year.from(createdAt.atZone(LIMA)).getValue(), id);
    }

    private static String required(String value, String field, int min, int max) {
        String clean = value == null ? "" : value.strip();
        if (clean.length() < min || clean.length() > max)
            throw new IllegalArgumentException("The " + field + " must have between " + min + " and " + max + " characters");
        return clean;
    }

    private static String optional(String value, int max) {
        if (value == null || value.isBlank()) return null;
        String clean = value.strip();
        if (clean.length() > max) throw new IllegalArgumentException("The guardian name is too long");
        return clean;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public DocumentType getDocumentType() { return documentType; }
    public String getDocumentNumber() { return documentNumber; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getGuardianName() { return guardianName; }
    public ContractedItem getItem() { return item; }
    public Long getAmountCents() { return amountCents; }
    public String getItemDescription() { return itemDescription; }
    public ComplaintKind getKind() { return kind; }
    public String getDetail() { return detail; }
    public String getRequest() { return request; }
    public Instant getCreatedAt() { return createdAt; }
}
