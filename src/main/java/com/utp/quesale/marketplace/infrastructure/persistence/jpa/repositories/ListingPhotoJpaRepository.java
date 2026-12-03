package com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingPhotoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ListingPhotoJpaRepository extends JpaRepository<ListingPhotoJpaEntity, Long> {
    long countByListing_Id(Long listingId);

    @Query("select p.listing.id, p.photoKey from ListingPhotoJpaEntity p where p.listing.id in :ids order by p.position, p.id")
    List<Object[]> findKeys(@Param("ids") Collection<Long> listingIds);

    Optional<ListingPhotoJpaEntity> findByPhotoKey(String photoKey);

    @Modifying
    @Query("delete from ListingPhotoJpaEntity p where p.listing.id = :listing and p.photoKey = :key")
    int deleteOne(@Param("listing") Long listingId, @Param("key") String key);
}
