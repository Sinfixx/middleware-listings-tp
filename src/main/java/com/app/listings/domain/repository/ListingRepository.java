package com.app.listings.domain.repository;

import com.app.listings.domain.entity.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import com.app.listings.domain.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Listing repository. Only JpaRepository is exposed by the skeleton.
 * Add your domain-specific queries here (e.g. findByCategory,
 * findByOwner, geo search by lat/lng, pagination, filters,
 * active=false visibility, etc.) as needed by exercise.md Steps 2, 6 and 9.
 */
public interface ListingRepository extends JpaRepository<Listing, Long> {

    @Query("""
        SELECT l FROM Listing l
        WHERE (:category IS NULL OR l.category = :category)
          AND (:maxPrice IS NULL OR l.price <= :maxPrice)
          AND (l.active = true OR l.ownerSub = :callerSub)
        """)
    Page<Listing> search(@Param("category") Category category,
                         @Param("maxPrice") BigDecimal maxPrice,
                         @Param("callerSub") String callerSub,
                         Pageable pageable);

    @Query("""
        SELECT l FROM Listing l
        WHERE l.id = :id
          AND (l.active = true OR l.ownerSub = :callerSub)
        """)
    Optional<Listing> findVisibleById(@Param("id") Long id,
                                      @Param("callerSub") String callerSub);
}
