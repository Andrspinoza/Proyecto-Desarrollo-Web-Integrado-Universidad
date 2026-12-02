package com.utp.quesale.marketplace.application.commands;

import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;

public record PublishListingCommand(Long sellerId, ListingCategory category, String title, String description, long priceCents) {
}
