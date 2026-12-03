package com.utp.quesale.complaints.domain.repositories;

import com.utp.quesale.complaints.domain.aggregates.Complaint;

import java.util.Optional;

public interface ComplaintRepository {
    Complaint save(Complaint complaint);

    Optional<Complaint> findById(Long id);
}
