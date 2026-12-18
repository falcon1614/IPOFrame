package com.ipoframe.ipocore.discovery.application;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.*;
import com.ipoframe.ipocore.offering.infrastructure.persistence.repository.*;
import com.ipoframe.ipocore.listing.infrastructure.persistence.repository.ListingRepository;
import com.ipoframe.ipocore.calendar.infrastructure.persistence.repository.OfferingEventRepository;
import com.ipoframe.ipocore.shared.exception.ResourceNotFoundException;
import com.ipoframe.ipocore.shared.web.*;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class IpoDiscoveryService {

    private final OfferingRepository offerings;
    private final OfferingSecurityRepository terms;
    private final ListingRepository listings;
    private final OfferingEventRepository events;

    public IpoDiscoveryService(
        OfferingRepository offerings,
        OfferingSecurityRepository terms,
        ListingRepository listings,
        OfferingEventRepository events
    ) {
        this.offerings = offerings;
        this.terms = terms;
        this.listings = listings;
        this.events = events;
    }

    public PageResponse<Ipo> discover(
        OfferingStatus status,
        String country,
        String exchange,
        int page,
        int size
    ) {
        var pageable = ApiParameters.page(
            page,
            size,
            Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.asc("id")
            )
        );

        return PageResponse.from(
            offerings.discoverIpos(
                OfferingType.IPO,
                status,
                ApiParameters.country(country),
                ApiParameters.mic(exchange),
                pageable
            ).map(DiscoveryMapper::ipo)
        );
    }

    private OfferingEntity requireIpo(UUID id) {
        return offerings.findDetailedById(id)
            .filter(o ->
                o.getOfferingType() == OfferingType.IPO
            )
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "IPO not found: " + id
                )
            );
    }

    public IpoDetails details(UUID id) {

        var offering = requireIpo(id);

        return new IpoDetails(
            DiscoveryMapper.ipo(offering),
            DiscoveryMapper.company(offering.getCompany()),
            offering.getDescription(),
            terms.findByOffering_IdOrderByIdAsc(id)
                .stream()
                .map(DiscoveryMapper::terms)
                .toList(),
            listings(id),
            events(id)
        );
    }

    public List<Listing> listings(UUID id) {
        requireIpo(id);

        return listings
            .findByOffering_IdOrderByIdAsc(id)
            .stream()
            .map(DiscoveryMapper::listing)
            .toList();
    }

    public List<Event> events(UUID id) {
        requireIpo(id);

        return events
            .findByOffering_IdOrderByEventDateAscEventAtAscIdAsc(id)
            .stream()
            .map(DiscoveryMapper::event)
            .toList();
    }
}
