package com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingJpaEntity;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories.ListingJpaRepository;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ListingRepositoryAdapter implements ListingRepository {
    private final ListingJpaRepository repository;
    private final EntityManager entityManager;

    public ListingRepositoryAdapter(ListingJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public Listing save(Listing listing) {
        ListingJpaEntity entity = new ListingJpaEntity();
        entity.setId(listing.getId());
        entity.setSeller(entityManager.getReference(StudentJpaEntity.class, listing.getSellerId()));
        entity.setUniversity(entityManager.getReference(UniversityJpaEntity.class, listing.getUniversityId()));
        entity.setCategory(listing.getCategory());
        entity.setTitle(listing.getTitle());
        entity.setDescription(listing.getDescription());
        entity.setPriceCents(listing.getPriceCents());
        entity.setStatus(listing.getStatus());
        entity.setCreatedAt(listing.getCreatedAt());
        entity.setUpdatedAt(listing.getUpdatedAt());
        return toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Listing> findById(Long id) {
        return repository.findById(id).map(ListingRepositoryAdapter::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Listing> findActive(Long universityId, ListingCategory category, int limit) {
        return repository.findOpen(universityId, ListingStatus.ACTIVE, category, PageRequest.of(0, limit)).stream()
                .map(ListingRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Listing> findBySeller(Long sellerId, int limit) {
        return repository.findBySeller(sellerId, PageRequest.of(0, limit)).stream()
                .map(ListingRepositoryAdapter::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveBySeller(Long sellerId) {
        return repository.countBySeller_IdAndStatus(sellerId, ListingStatus.ACTIVE);
    }

    private static Listing toDomain(ListingJpaEntity entity) {
        return new Listing(entity.getId(), entity.getSeller().getId(), entity.getUniversity().getId(), entity.getCategory(),
                entity.getTitle(), entity.getDescription(), entity.getPriceCents(), entity.getStatus(),
                entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
