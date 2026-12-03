package com.utp.quesale.marketplace.domain;

import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ListingPhotoTest {
    @Test
    void detectsSupportedImageFormats() {
        assertEquals("image/jpeg", ListingPhoto.create(1L, new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff}).contentType());
        assertEquals("image/png", ListingPhoto.create(1L, new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10}).contentType());
        assertEquals("image/webp", ListingPhoto.create(1L, new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'}).contentType());
    }

    @Test
    void rejectsEmptyUnsupportedAndOversizedImages() {
        assertThrows(IllegalArgumentException.class, () -> ListingPhoto.create(1L, new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> ListingPhoto.create(1L, new byte[]{1, 2, 3}));
        byte[] oversized = new byte[ListingPhoto.MAX_BYTES + 1];
        oversized[0] = (byte) 0xff;
        oversized[1] = (byte) 0xd8;
        oversized[2] = (byte) 0xff;
        assertThrows(IllegalArgumentException.class, () -> ListingPhoto.create(1L, oversized));
    }
}
