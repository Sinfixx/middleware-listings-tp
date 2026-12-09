package com.app.listings.web.controller;

import com.app.listings.application.service.ListingService;
import com.app.listings.application.service.UserService;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingResponseDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.data.web.PageableDefault;

import java.net.URI;
import java.util.List;
import java.math.BigDecimal;
import com.app.listings.domain.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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
    private final UserService userService;

    public ListingController(ListingService listingService, UserService userService) {
        this.listingService = listingService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ListingResponseDto> create(
            @Valid @RequestBody ListingRequestDto request,
            Authentication authentication) {
        User owner = userService.findByEmail(authentication.getName());
        Listing listing = listingService.create(owner.getId(), request);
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
            @PageableDefault(size = 20) Pageable pageable) {
        return listingService.list(category, maxPrice, pageable)
                .map(ListingResponseDto::from);
    }

    @GetMapping("/{id}")
    public ListingResponseDto get(
            @PathVariable Long id,
            Authentication authentication) {
        User requester = userService.findByEmail(authentication.getName());
        Listing listing = listingService.findById(id, requester.getId());
        return ListingResponseDto.from(listing);
    }

    @PutMapping("/{id}")
    public ListingResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody ListingRequestDto request,
            Authentication authentication) {
        User requester = userService.findByEmail(authentication.getName());
        Listing listing = listingService.update(id, requester.getId(), request);
        return ListingResponseDto.from(listing);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication authentication) {
        User requester = userService.findByEmail(authentication.getName());
        listingService.delete(id, requester.getId());
    }
}
