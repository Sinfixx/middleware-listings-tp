package com.app.listings.application.service;

import com.app.listings.domain.Category;
import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.web.dto.ListingRequestDto;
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
import java.util.Objects;

/**
 * ListingService implementation.
 * To be completed according to exercise.md (Steps 2-3 - CRUD & security,
 * Step 6 - versioning, Step 7 - geolocation).
 */
@Service
@Transactional
public class ListingServiceImpl implements ListingService {

    private final ListingRepository listingRepository;
    private final Counter creationsCounter;

    public ListingServiceImpl(
            ListingRepository listingRepository,
            MeterRegistry meterRegistry) {
        this.listingRepository = listingRepository;
        this.creationsCounter = Counter.builder("listings.creations")
                .description("Number of listings successfully created")
                .register(meterRegistry);
    }

    @Override
    public Listing create(String ownerSub, ListingRequestDto dto) {
        Listing listing = new Listing()
                .withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory())
                .withCreationDate(Instant.now().truncatedTo(ChronoUnit.MICROS))
                .withActive(true)
                .withOwnerSub(ownerSub);

        Listing savedListing = listingRepository.save(listing);
        creationsCounter.increment();
        return savedListing;
    }

    @Override
    @Transactional(readOnly = true)
    public Listing findById(Long id, String requestingUserSub) {
        return loadVisible(id, requestingUserSub);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Listing> list(Category category,
                              BigDecimal maxPrice,
                              String callerSub,
                              Pageable pageable) {
        return listingRepository.search(category, maxPrice, callerSub, pageable);
    }

    @Override
    public Listing update(Long id, String requestingUserSub, ListingRequestDto dto) {
        Listing listing = loadVisible(id, requestingUserSub);
        checkOwner(listing, requestingUserSub);

        listing.withTitle(dto.getTitle())
                .withDescription(dto.getDescription())
                .withPrice(dto.getPrice())
                .withCategory(dto.getCategory());

        if (dto.getActive() != null) {
            listing.withActive(dto.getActive());
        }

        return listingRepository.save(listing);
    }

    @Override
    public void delete(Long id, String requestingUserSub) {
        Listing listing = loadVisible(id, requestingUserSub);
        checkOwner(listing, requestingUserSub);

        listingRepository.delete(listing);
    }

    /** Charge l'annonce si l'appelant a le droit de la voir, sinon 404. */
    private Listing loadVisible(Long id, String callerSub) {
        return listingRepository.findVisibleById(id, callerSub)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", id));
    }

    /** Vérifie que l'appelant est le propriétaire, sinon 403. */
    private void checkOwner(Listing listing, String callerSub) {
        if (callerSub == null || !Objects.equals(listing.getOwnerSub(), callerSub)) {
            throw new AccessDeniedException("Not the owner of listing " + listing.getId());
        }
    }
}