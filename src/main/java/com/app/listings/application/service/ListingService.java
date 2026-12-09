package com.app.listings.application.service;

import com.app.listings.domain.entity.Listing;
import com.app.listings.web.dto.ListingRequestDto;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.app.listings.domain.Category;

/**
 * Listing service - application port.
 * Implement the business logic:
 *   - CRUD (create, read, update, delete)
 *   - visibility rules (private fields depending on role)
 *   - activation / deactivation
 *   - ownership check (403 if not owner)
 *   - geolocation (Nominatim consumption with fallback)
 */
public interface ListingService {

    Listing create(Long ownerId, ListingRequestDto dto);

    Listing findById(Long id, Long requestingUserId);

    Page<Listing> list(Category category, BigDecimal maxPrice, Pageable pageable);

    void update(Long id, Long requestingUserId, Object dto);

    void delete(Long id, Long requestingUserId);
}
