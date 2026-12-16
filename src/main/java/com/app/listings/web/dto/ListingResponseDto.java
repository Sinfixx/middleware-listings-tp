package com.app.listings.web.dto;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * RESPONSE (output) DTO for a listing.
 */
public class ListingResponseDto {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Category category;
    private Instant creationDate;
    private Boolean active;
    private Boolean negotiable;
    private String streetAddress;
    private String city;
    private String postalCode;
    private String country;
    private Double latitude;
    private Double longitude;

    protected ListingResponseDto() {
    }

    public static ListingResponseDto from(Listing listing) {
        if (listing == null) {
            return null;
        }
        return new ListingResponseDto()
                .withId(listing.getId())
                .withTitle(listing.getTitle())
                .withDescription(listing.getDescription())
                .withPrice(listing.getPrice())
                .withCategory(listing.getCategory())
                .withCreationDate(listing.getCreationDate());
                .withActive(listing.isActive());
                .withOwner(listing.getOwner());
                .withNegotiable(listing.getNegotiable());
                .withStreetAddress(listing.getStreetAddress());
                .withCity(listing.getCity());
                .withPostalCode(listing.getPostalCode());
                .withCountry(listing.getCountry());
                .withLatitude(listing.latitude());
                .withLongitude(listing.longitude());
    }

    public Long getId() {
        return id;
    }

    public ListingResponseDto withId(Long id) {
        this.id = id;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public ListingResponseDto withTitle(String title) {
        this.title = title;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ListingResponseDto withDescription(String description) {
        this.description = description;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public ListingResponseDto withPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public Category getCategory() {
        return category;
    }

    public ListingResponseDto withCategory(Category category) {
        this.category = category;
        return this;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public ListingResponseDto withCreationDate(Instant creationDate) {
        this.creationDate = creationDate;
        return this;
    }
}
