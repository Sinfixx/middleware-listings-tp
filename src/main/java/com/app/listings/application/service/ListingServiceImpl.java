package com.app.listings.application.service;

import com.app.listings.domain.entity.Listing;
import com.app.listings.domain.entity.User;
import com.app.listings.domain.exception.ResourceNotFoundException;
import com.app.listings.domain.repository.ListingRepository;
import com.app.listings.domain.repository.UserRepository;
import com.app.listings.web.dto.ListingRequestDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;
import com.app.listings.domain.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

        Listing savedListing = listingRepository.save(listing);
        creationsCounter.increment();
        return savedListing;
    }

    @Override
    @Transactional(readOnly = true)
    public Listing findById(Long id, Long requestingUserId) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Listing", id));
    }
      
    @Transactional(readOnly = true)
    public Page<Listing> list(Category category, BigDecimal maxPrice, Pageable pageable) {
        return listingRepository.search(category, maxPrice, pageable);
    }

    @Override
    public Listing update(Long id, Long requestingUserId, ListingRequestDto dto) {
        Listing listing = findById(id, requestingUserId);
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
    public void delete(Long id, Long requestingUserId) {
        Listing listing = findById(id, requestingUserId);
        listingRepository.delete(listing);
    }
}
