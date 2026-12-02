package com.utp.quesale.marketplace.infrastructure.persistence.jpa.repositories;

import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;
import com.utp.quesale.marketplace.infrastructure.persistence.jpa.entities.ListingJpaEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ListingJpaRepository extends JpaRepository<ListingJpaEntity, Long> {
    @Query("select l from ListingJpaEntity l join fetch l.seller where l.university.id = :university and l.status = :status and (:category is null or l.category = :category) order by l.createdAt desc, l.id desc")
    List<ListingJpaEntity> findOpen(@Param("university") Long university, @Param("status") ListingStatus status,
                                    @Param("category") ListingCategory category, Pageable pageable);

    @Query("select l from ListingJpaEntity l join fetch l.seller where l.seller.id = :seller order by l.createdAt desc, l.id desc")
    List<ListingJpaEntity> findBySeller(@Param("seller") Long seller, Pageable pageable);

    long countBySeller_IdAndStatus(Long sellerId, ListingStatus status);
}
