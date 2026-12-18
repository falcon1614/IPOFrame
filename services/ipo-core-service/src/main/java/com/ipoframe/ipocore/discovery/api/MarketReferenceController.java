package com.ipoframe.ipocore.discovery.api;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.discovery.application.MarketReferenceService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class MarketReferenceController {

    private final MarketReferenceService service;

    public MarketReferenceController(
        MarketReferenceService service
    ) {
        this.service = service;
    }

    @GetMapping("/countries")
    public List<Country> countries() {
        return service.countries();
    }

    @GetMapping("/currencies")
    public List<Currency> currencies() {
        return service.currencies();
    }

    @GetMapping("/exchanges")
    public List<Exchange> exchanges(
        @RequestParam(required = false) String country
    ) {
        return service.exchanges(country);
    }
}
