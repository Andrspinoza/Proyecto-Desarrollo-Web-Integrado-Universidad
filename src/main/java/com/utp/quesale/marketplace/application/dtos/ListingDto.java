package com.utp.quesale.marketplace.application.dtos;

import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;

import java.time.Instant;

public record ListingDto(Long id, Long sellerId, String sellerName, ListingCategory category, String title,
                         String description, long priceCents, ListingStatus status, boolean mine, Instant createdAt) {
}
