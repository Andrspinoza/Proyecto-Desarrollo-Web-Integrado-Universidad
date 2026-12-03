package com.utp.quesale.complaints.interfaces.resources;

import com.utp.quesale.complaints.domain.valueobjects.ComplaintKind;
import com.utp.quesale.complaints.domain.valueobjects.ContractedItem;
import com.utp.quesale.complaints.domain.valueobjects.DocumentType;
import jakarta.validation.constraints.*;

public record FileComplaintResource(@NotBlank @Size(max = 120) String fullName, @NotNull DocumentType documentType,
                                    @NotBlank @Size(max = 20) String documentNumber, @NotBlank @Size(max = 200) String address,
                                    @NotBlank @Size(max = 20) String phone, @NotBlank @Email @Size(max = 120) String email,
                                    @Size(max = 120) String guardianName, @NotNull ContractedItem item,
                                    @PositiveOrZero Long amountCents, @NotBlank @Size(max = 500) String itemDescription,
                                    @NotNull ComplaintKind kind, @NotBlank @Size(max = 2000) String detail,
                                    @NotBlank @Size(max = 1000) String request) {
}
