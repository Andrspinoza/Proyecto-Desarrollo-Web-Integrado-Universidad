package com.utp.quesale.complaints.application.commands;

import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;

public record FileComplaintCommand(String fullName, DocumentType documentType, String documentNumber, String address,
                                   String phone, String email, String guardianName, ContractedItem item, Long amountCents,
                                   String itemDescription, ComplaintKind kind, String detail, String request) {
}
