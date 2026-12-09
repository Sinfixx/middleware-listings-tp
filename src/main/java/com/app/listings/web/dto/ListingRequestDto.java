package com.app.listings.web.dto;

import com.app.listings.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * REQUEST (input) DTO for creating / updating a listing.
 */
public class ListingRequestDto {

    @NotBlank(message = "title is required")
    @Size(max = 120, message = "title must be 120 characters or fewer")
    private String title;

    @Size(max = 2000, message = "description must be 2000 characters or fewer")
    private String description;

    @NotNull(message = "price is required")
    @Positive(message = "price must be positive")
    private BigDecimal price;

    @NotNull(message = "category is required")
    private Category category;

    private Boolean active;

    protected ListingRequestDto() {
    }

    public ListingRequestDto(String title, String description, BigDecimal price, Category category) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public ListingRequestDto withTitle(String title) {
        this.title = title;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ListingRequestDto withDescription(String description) {
        this.description = description;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public ListingRequestDto withPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public Category getCategory() {
        return category;
    }

    public ListingRequestDto withCategory(Category category) {
        this.category = category;
        return this;
    }

    public Boolean getActive() {
        return active;
    }

    public ListingRequestDto withActive(Boolean active) {
        this.active = active;
        return this;
    }
}
