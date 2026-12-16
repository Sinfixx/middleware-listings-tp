package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingResponseDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;

/**
 * LISTINGS controller - base version (before versioning).
 *
 * To do (exercise.md):
 *  - Step 2: wire the five endpoints, pagination (Page) + filters
 *    (category, maxPrice), 201 + Location, 204 on delete
 *  - Step 3: anonymous reads (caller = null); owner-only and hidden-listing
 *    rules are enforced in the service
 *  - Step 6: declare each endpoint for version "1" and "2" (query parameter
 *    ?version=V1|V2, configured in ApiVersioningConfig), V2 visibility
 *  - Step 9 (bonus): distance search on the V2 list
 *
 * The response DTO illustrates the domain/DTO separation.
 */
@RestController
@RequestMapping("/listings")
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    public ResponseEntity<ListingResponseDto> create(
            @Valid @RequestBody ListingRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {
        Listing listing = listingService.create(jwt.getSubject(), request);
        ListingResponseDto response = ListingResponseDto.from(listing);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(listing.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public Page<ListingResponseDto> list(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 20) Pageable pageable,
            @AuthenticationPrincipal Jwt jwt) {
        Page<Listing> page = listingService.list(category, maxPrice, subject(jwt), pageable);
        return page.map(ListingResponseDto::from);
    }

    @GetMapping("/{id}")
    public ListingResponseDto get(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {
        Listing listing = listingService.findById(id, subject(jwt));
        return ListingResponseDto.from(listing);
    }

    @PutMapping("/{id}")
    public ListingResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody ListingRequestDto request,
            @AuthenticationPrincipal Jwt jwt) {
        Listing listing = listingService.update(id, jwt.getSubject(), request);
        return ListingResponseDto.from(listing);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        listingService.delete(id, jwt.getSubject());
    }

    private String subject(Jwt jwt) {
        return jwt == null ? null : jwt.getSubject();
    }
}