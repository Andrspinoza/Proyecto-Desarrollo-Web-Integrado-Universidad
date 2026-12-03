package com.utp.quesale.marketplace.interfaces.assemblers;

import com.utp.quesale.marketplace.application.dtos.ListingDto;
import com.utp.quesale.marketplace.interfaces.resources.ListingResource;

public final class ListingResourceAssembler {
    private ListingResourceAssembler() {
    }

    public static ListingResource toResource(ListingDto dto) {
        return new ListingResource(dto.id(), dto.sellerId(), dto.sellerName(), dto.category(), dto.title(),
                dto.description(), dto.priceCents(), dto.status(), dto.mine(), dto.createdAt(), dto.tags(), dto.photoUrls());
    }
}
