package com.utp.quesale.marketplace.domain.aggregates;

import com.utp.quesale.marketplace.domain.exceptions.ListingNotYoursException;
import com.utp.quesale.marketplace.domain.exceptions.ProhibitedListingException;
import com.utp.quesale.marketplace.domain.services.ProhibitedContentPolicy;
import com.utp.quesale.marketplace.domain.valueobjects.ListingCategory;
import com.utp.quesale.marketplace.domain.valueobjects.ListingStatus;

import java.text.Normalizer;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Listing {
    public static final int MAX_TITLE = 80;
    public static final int MAX_DESCRIPTION = 1000;
    public static final long MAX_PRICE_CENTS = 10_000_000L;
    public static final int MAX_HASHTAGS = 8;
    private static final Pattern HASHTAG = Pattern.compile("#([\\p{L}\\p{N}_]{2,30})");

    private final Long id;
    private final Long sellerId;
    private final Long universityId;
    private final ListingCategory category;
    private final String title;
    private final String description;
    private final long priceCents;
    private ListingStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public Listing(Long id, Long sellerId, Long universityId, ListingCategory category, String title, String description,
                   long priceCents, ListingStatus status, Instant createdAt, Instant updatedAt) {
        if (sellerId == null || sellerId <= 0) throw new IllegalArgumentException("Seller id must be positive");
        if (universityId == null || universityId <= 0) throw new IllegalArgumentException("University id must be positive");
        if (category == null) throw new IllegalArgumentException("Category is required");
        String cleanTitle = title == null ? "" : title.strip();
        if (cleanTitle.length() < 3 || cleanTitle.length() > MAX_TITLE)
            throw new IllegalArgumentException("The title must have between 3 and " + MAX_TITLE + " characters");
        String cleanDescription = description == null ? "" : description.strip();
        if (cleanDescription.length() > MAX_DESCRIPTION)
            throw new IllegalArgumentException("The description has at most " + MAX_DESCRIPTION + " characters");
        if (priceCents < 0 || priceCents > MAX_PRICE_CENTS) throw new IllegalArgumentException("The price is out of range");
        if (status == null || createdAt == null || updatedAt == null) throw new IllegalArgumentException("Status and dates are required");
        this.id = id;
        this.sellerId = sellerId;
        this.universityId = universityId;
        this.category = category;
        this.title = cleanTitle;
        this.description = cleanDescription;
        this.priceCents = priceCents;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Listing publish(Long sellerId, Long universityId, ListingCategory category, String title,
                                  String description, long priceCents, Instant now) {
        Listing listing = new Listing(null, sellerId, universityId, category, title, description, priceCents,
                ListingStatus.ACTIVE, now, now);
        if (ProhibitedContentPolicy.isProhibited(listing.title, listing.description)) throw new ProhibitedListingException();
        return listing;
    }

    public void markSold(Long requesterId, Instant now) {
        requireSeller(requesterId);
        requireActive();
        status = ListingStatus.SOLD;
        updatedAt = now;
    }

    public void remove(Long requesterId, Instant now) {
        requireSeller(requesterId);
        if (status == ListingStatus.REMOVED) throw new IllegalStateException("The listing is already removed");
        status = ListingStatus.REMOVED;
        updatedAt = now;
    }

    public void hide(Instant now) {
        if (status != ListingStatus.ACTIVE) return;
        status = ListingStatus.HIDDEN;
        updatedAt = now;
    }

    public List<String> hashtags() {
        Set<String> tags = new LinkedHashSet<>();
        Matcher matcher = HASHTAG.matcher(title + " " + description);
        while (matcher.find() && tags.size() < MAX_HASHTAGS) {
            tags.add(Normalizer.normalize(matcher.group(1).toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", ""));
        }
        return List.copyOf(tags);
    }

    public boolean isSoldBy(Long studentId) {
        return sellerId.equals(studentId);
    }

    public boolean isOpen() {
        return status == ListingStatus.ACTIVE;
    }

    private void requireSeller(Long requesterId) {
        if (!sellerId.equals(requesterId)) throw new ListingNotYoursException(id);
    }

    private void requireActive() {
        if (status != ListingStatus.ACTIVE) throw new IllegalStateException("The listing is not active");
    }

    public Long getId() { return id; }
    public Long getSellerId() { return sellerId; }
    public Long getUniversityId() { return universityId; }
    public ListingCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public long getPriceCents() { return priceCents; }
    public ListingStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
