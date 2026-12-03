package com.utp.quesale.marketplace.application;

import com.utp.quesale.marketplace.application.handlers.commands.ListingPhotoHandler;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.TooManyListingPhotosException;
import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.shared.domain.features.FeatureFlags;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListingPhotoHandlerTest {
    private final ListingRepository listings = mock(ListingRepository.class);
    private final ListingPhotoRepository photos = mock(ListingPhotoRepository.class);
    private final ListingPhotoHandler handler = new ListingPhotoHandler(listings, photos, mock(FeatureFlags.class));

    @Test
    void onlyOwnerCanAddAndLimitIsFour() {
        Listing listing = mock(Listing.class);
        when(listings.findById(3L)).thenReturn(Optional.of(listing));
        when(listing.isSoldBy(1L)).thenReturn(true);
        when(listing.isOpen()).thenReturn(true);
        byte[] image = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
        assertThrows(ListingNotYoursException.class, () -> handler.add(2L, 3L, image));
        when(photos.countByListing(3L)).thenReturn(4L);
        assertThrows(TooManyListingPhotosException.class, () -> handler.add(1L, 3L, image));
        verify(photos, never()).add(any(), anyInt());
    }
}
