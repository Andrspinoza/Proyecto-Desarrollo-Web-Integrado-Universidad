package com.utp.quesale.marketplace.application.queries;

import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;

public record SearchListingsQuery(Long viewerId, ListingCategory category, String text) {
}
