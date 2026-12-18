package com.ipoframe.ipocore.discovery.api;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.Statistics;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.repository.OfferingRepository;
import com.ipoframe.ipocore.listing.infrastructure.persistence.entity.ListingStatus;
import com.ipoframe.ipocore.listing.infrastructure.persistence.repository.ListingRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/statistics")
public class StatisticsController {

    private final OfferingRepository offerings;
    private final ListingRepository listings;

    public StatisticsController(
        OfferingRepository offerings,
        ListingRepository listings
    ) {
        this.offerings = offerings;
        this.listings = listings;
    }

    private long count(OfferingStatus status) {
        return offerings.countByOfferingTypeAndStatus(
            OfferingType.IPO, status
        );
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Statistics statistics() {
        return new Statistics(
            count(OfferingStatus.UPCOMING),
            count(OfferingStatus.OPEN),
            count(OfferingStatus.CLOSED),
            count(OfferingStatus.COMPLETED),
            listings.countByListingStatus(
                ListingStatus.LISTED
            ),
            Instant.now()
        );
    }
}
