package com.utp.quesale.marketplace.interfaces;

import com.utp.quesale.marketplace.application.handlers.commands.ListingPhotoHandler;
import com.utp.quesale.marketplace.domain.repositories.ListingPhotoRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingPhoto;
import com.utp.quesale.marketplace.interfaces.controllers.ListingPhotosController;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Optional;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ListingPhotosControllerTest {
    @Test
    void uploadsDownloadsAndDeletesPhotos() throws Exception {
        ListingPhotoHandler commands = mock(ListingPhotoHandler.class);
        ListingPhotoRepository photos = mock(ListingPhotoRepository.class);
        var mvc = MockMvcBuilders.standaloneSetup(new ListingPhotosController(commands, photos)).build();
        byte[] jpeg = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
        when(commands.add(eq(7L), eq(2L), any())).thenReturn("photo-key");
        when(photos.findByKey("photo-key")).thenReturn(Optional.of(new ListingPhoto(2L, "photo-key", "image/jpeg", jpeg)));
        mvc.perform(multipart("/api/v1/listings/2/photos")
                .file(new MockMultipartFile("file", "foto.jpg", "image/jpeg", jpeg)).header("X-Student-Id", "7"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.photoUrl").value("/api/v1/listing-photos/photo-key"));
        mvc.perform(get("/api/v1/listing-photos/photo-key")).andExpect(status().isOk())
                .andExpect(content().contentType("image/jpeg")).andExpect(content().bytes(jpeg))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        mvc.perform(delete("/api/v1/listings/2/photos/photo-key").header("X-Student-Id", "7"))
                .andExpect(status().isNoContent());
        verify(commands).remove(7L, 2L, "photo-key");
    }
}
