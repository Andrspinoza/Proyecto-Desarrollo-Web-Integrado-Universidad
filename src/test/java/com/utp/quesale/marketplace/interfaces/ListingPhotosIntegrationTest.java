package com.utp.quesale.marketplace.interfaces;

import com.utp.quesale.iam.infrastructure.persistence.jpa.entities.UniversityJpaEntity;
import com.utp.quesale.iam.infrastructure.security.JwtHttpFilter;
import com.utp.quesale.iam.infrastructure.security.JwtService;
import com.utp.quesale.marketplace.domain.aggregates.Listing;
import com.utp.quesale.marketplace.domain.repositories.ListingRepository;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.profiles.infrastructure.persistence.jpa.entities.StudentJpaEntity;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import java.time.Instant;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:listingphotoflow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=", "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop", "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long",
        "app.features.marketplace=true"
})
@Transactional
class ListingPhotosIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired EntityManager entityManager;
    @Autowired ListingRepository listings;

    @Test
    void authenticatedOwnerUploadsAndDeletesPhotoWhileOthersCannot() throws Exception {
        Instant now = Instant.now();
        UniversityJpaEntity university = new UniversityJpaEntity();
        university.setName("Fotos U");
        university.setEmailDomain("fotos.example");
        university.setActive(true);
        university.setCreatedAt(now);
        entityManager.persist(university);
        StudentJpaEntity seller = student(university, "seller@fotos.example", java.util.UUID.randomUUID().toString(), now);
        StudentJpaEntity other = student(university, "other@fotos.example", java.util.UUID.randomUUID().toString(), now);
        Listing listing = listings.save(Listing.publish(seller.getId(), university.getId(), ListingCategory.BOOK, "Libro", "", 1000, now));
        entityManager.flush();
        var jwt = new JwtService("a-secret-with-at-least-32-bytes-long");
        var mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(new JwtHttpFilter(jwt, true)).build();
        byte[] data = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
        String sellerToken = "Bearer " + jwt.issue(seller.getId());
        String otherToken = "Bearer " + jwt.issue(other.getId());
        String json = mvc.perform(multipart("/api/v1/listings/" + listing.getId() + "/photos")
                .file(new MockMultipartFile("file", "x.jpg", "image/jpeg", data)).header("Authorization", sellerToken))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String url = json.replaceAll(".*\\\"photoUrl\\\":\\\"([^\\\"]+)\\\".*", "$1");
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().bytes(data));
        mvc.perform(get("/api/v1/listings/" + listing.getId()).header("Authorization", sellerToken))
                .andExpect(status().isOk()).andExpect(jsonPath("$.photoUrls[0]").value(url));
        String key = url.substring(url.lastIndexOf('/') + 1);
        mvc.perform(delete("/api/v1/listings/" + listing.getId() + "/photos/" + key).header("Authorization", otherToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/listings/" + listing.getId() + "/photos/" + key).header("Authorization", sellerToken))
                .andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    private StudentJpaEntity student(UniversityJpaEntity university, String email, String recordId, Instant now) {
        StudentJpaEntity student = new StudentJpaEntity();
        student.setRecordId(recordId);
        student.setUniversity(university);
        student.setEmail(email);
        student.setFirstName("Ana");
        student.setLastName("Perez");
        student.setCreatedAt(now);
        entityManager.persist(student);
        return student;
    }
}
