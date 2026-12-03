package com.utp.quesale.complaints.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.complaints.domain.aggregates.Complaint;
import com.utp.quesale.complaints.domain.repositories.ComplaintRepository;
import com.utp.quesale.complaints.infrastructure.persistence.jpa.entities.ComplaintJpaEntity;
import com.utp.quesale.complaints.infrastructure.persistence.jpa.repositories.ComplaintJpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class ComplaintRepositoryAdapter implements ComplaintRepository {
    private final ComplaintJpaRepository repository;

    public ComplaintRepositoryAdapter(ComplaintJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Complaint save(Complaint complaint) {
        ComplaintJpaEntity e = new ComplaintJpaEntity();
        e.setId(complaint.getId());
        e.setFullName(complaint.getFullName());
        e.setDocumentType(complaint.getDocumentType());
        e.setDocumentNumber(complaint.getDocumentNumber());
        e.setAddress(complaint.getAddress());
        e.setPhone(complaint.getPhone());
        e.setEmail(complaint.getEmail());
        e.setGuardianName(complaint.getGuardianName());
        e.setItem(complaint.getItem());
        e.setAmountCents(complaint.getAmountCents());
        e.setItemDescription(complaint.getItemDescription());
        e.setKind(complaint.getKind());
        e.setDetail(complaint.getDetail());
        e.setRequest(complaint.getRequest());
        e.setCreatedAt(complaint.getCreatedAt());
        return toDomain(repository.save(e));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Complaint> findById(Long id) {
        return repository.findById(id).map(ComplaintRepositoryAdapter::toDomain);
    }

    private static Complaint toDomain(ComplaintJpaEntity e) {
        return new Complaint(e.getId(), e.getFullName(), e.getDocumentType(), e.getDocumentNumber(), e.getAddress(), e.getPhone(),
                e.getEmail(), e.getGuardianName(), e.getItem(), e.getAmountCents(), e.getItemDescription(), e.getKind(),
                e.getDetail(), e.getRequest(), e.getCreatedAt());
    }
}
