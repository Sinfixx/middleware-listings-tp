package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import com.app.listings.web.dto.ListingRequestV2Dto;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * ListingService implementation.
 * To be completed according to exercise.md (Steps 2-3 - CRUD & security,
 * Step 6 - versioning, Step 7 - geolocation).
 */
@Service
@Transactional
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final Counter creationsCounter;

    public ListingServiceImpl(
            ListingRepository listingRepository,
            UserRepository userRepository,
            MeterRegistry meterRegistry) {
        this.listingRepository = listingRepository;
        this.userRepository = userRepository;
        this.creationsCounter = Counter.builder("listings.creations")
                .description("Number of listings successfully created")
                .register(meterRegistry);
    }

    @Override
    public Listing create(Long ownerId, ListingRequestDto dto) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown user id " + ownerId));

        Listing listing = new Listing()
                .withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory())
                .withCreationDate(Instant.now().truncatedTo(ChronoUnit.MICROS))
                .withActive(true)
                .withOwner(owner);

        applyV2(listing, dto);
        Listing savedListing = listingRepository.save(listing);
        creationsCounter.increment();
        return savedListing;
    }

    @Override
    @Transactional(readOnly = true)
    public Listing findById(Long id, Long requestingUserId) {
        return loadVisible(id, requestingUserId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Listing> list(Category category,
                              BigDecimal maxPrice,
                              Long callerId,
                              Pageable pageable) {
        return listingRepository.search(category, maxPrice, callerId, pageable);
    }

    @Override
    public Listing update(Long id, Long requestingUserId, ListingRequestDto dto) {
        Listing listing = loadVisible(id, requestingUserId);
        checkOwner(listing, requestingUserId);

        listing.withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory());

        if (dto.getActive() != null) {
            listing.withActive(dto.getActive());
        }

        applyV2(listing, dto);

        return listingRepository.save(listing);
    }

    @Override
    public void delete(Long id, Long requestingUserId) {
        Listing listing = loadVisible(id, requestingUserId);
        checkOwner(listing, requestingUserId);

        listingRepository.delete(listing);
    }

    /** Charge l'annonce si l'appelant a le droit de la voir, sinon 404. */
    private Listing loadVisible(Long id, Long callerId) {
        return listingRepository.findVisibleById(id, callerId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", id));
    }

    /** Vérifie que l'appelant est le propriétaire, sinon 403. */
    private void checkOwner(Listing listing, Long callerId) {
        Long ownerId = listing.getOwner().getId();

        if (!ownerId.equals(callerId)) {
            throw new AccessDeniedException("Not the owner of listing " + listing.getId());
        }
    }

    private void applyV2(Listing listing, ListingRequestDto dto) {
    if (!(dto instanceof ListingRequestV2Dto v2)) {
        return;
    }
    if (v2.getNegotiable() != null) {
        listing.withNegotiable(v2.getNegotiable());
    }
    if (v2.getStreetAddress() != null) {
        listing.withStreetAddress(v2.getStreetAddress());
    }
    if (v2.getCity() != null) {
        listing.withCity(v2.getCity());
    }
    if (v2.getPostalCode() != null) {
        listing.withPostalCode(v2.getPostalCode());
    }
    if (v2.getCountry() != null) {
        listing.withCountry(v2.getCountry());
    }
    if (v2.getLatitude() != null) {
        listing.withLatitude(v2.getLatitude());
    }
    if (v2.getLongitude() != null) {
        listing.withLongitude(v2.getLongitude());
    }
}
}