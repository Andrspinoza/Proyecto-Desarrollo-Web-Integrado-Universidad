package com.utp.quesale.marketplace.interfaces.resources;

import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PublishListingResource(@NotNull ListingCategory category, @NotBlank @Size(max = 80) String title,
                                     @Size(max = 1000) String description,
                                     @NotNull @Min(0) @Max(10_000_000) Long priceCents) {
}
