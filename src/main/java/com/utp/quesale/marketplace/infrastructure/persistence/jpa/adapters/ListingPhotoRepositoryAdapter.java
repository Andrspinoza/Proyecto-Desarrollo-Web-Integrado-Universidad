package com.utp.quesale.marketplace.infrastructure.persistence.jpa.adapters;

import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingJpaEntity;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingPhotoJpaEntity;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories.ListingPhotoJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
@Transactional
public class ListingPhotoRepositoryAdapter implements ListingPhotoRepository {
    private final ListingPhotoJpaRepository repository;
    private final EntityManager entityManager;

    public ListingPhotoRepositoryAdapter(ListingPhotoJpaRepository repository, EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Override
    public void lockListing(Long listingId) {
        entityManager.find(ListingJpaEntity.class, listingId, LockModeType.PESSIMISTIC_WRITE);
    }

    @Override
    public void add(ListingPhoto photo, int position) {
        ListingPhotoJpaEntity entity = new ListingPhotoJpaEntity();
        entity.setListing(entityManager.getReference(ListingJpaEntity.class, photo.listingId()));
        entity.setPhotoKey(photo.key());
        entity.setContentType(photo.contentType());
        entity.setData(photo.data());
        entity.setPosition(position);
        repository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByListing(Long listingId) {
        return repository.countByListing_Id(listingId);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, List<String>> keysByListings(Collection<Long> listingIds) {
        if (listingIds.isEmpty()) return Map.of();
        Map<Long, List<String>> keys = new HashMap<>();
        for (Object[] row : repository.findKeys(listingIds))
            keys.computeIfAbsent((Long) row[0], id -> new ArrayList<>()).add((String) row[1]);
        return keys;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ListingPhoto> findByKey(String key) {
        return repository.findByPhotoKey(key)
                .map(e -> new ListingPhoto(e.getListing().getId(), e.getPhotoKey(), e.getContentType(), e.getData()));
    }

    @Override
    public boolean delete(Long listingId, String key) {
        return repository.deleteOne(listingId, key) > 0;
    }
}
