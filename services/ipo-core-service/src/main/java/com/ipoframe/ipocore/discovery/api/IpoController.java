package com.ipoframe.ipocore.discovery.api;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.discovery.application.IpoDiscoveryService;
import com.ipoframe.ipocore.offering.infrastructure.persistence.entity.OfferingStatus;
import com.ipoframe.ipocore.shared.web.PageResponse;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ipos")
public class IpoController {

    private final IpoDiscoveryService service;

    public IpoController(IpoDiscoveryService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<Ipo> discover(
        @RequestParam(required = false)
            OfferingStatus status,
        @RequestParam(required = false)
            String country,
        @RequestParam(required = false)
            String exchange,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.discover(
            status, country, exchange, page, size
        );
    }

    @GetMapping("/upcoming")
    public PageResponse<Ipo> upcoming(
        @RequestParam(required = false) String country,
        @RequestParam(required = false) String exchange,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.discover(
            OfferingStatus.UPCOMING,
            country, exchange, page, size
        );
    }

    @GetMapping("/open")
    public PageResponse<Ipo> open(
        @RequestParam(required = false) String country,
        @RequestParam(required = false) String exchange,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.discover(
            OfferingStatus.OPEN,
            country, exchange, page, size
        );
    }

    @GetMapping("/{id}")
    public IpoDetails details(@PathVariable UUID id) {
        return service.details(id);
    }

    @GetMapping("/{id}/listings")
    public List<Listing> listings(@PathVariable UUID id) {
        return service.listings(id);
    }

    @GetMapping("/{id}/events")
    public List<Event> events(@PathVariable UUID id) {
        return service.events(id);
    }
}
