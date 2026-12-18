package com.ipoframe.ipocore.discovery.api;

import com.ipoframe.ipocore.discovery.api.dto.DiscoveryDtos.*;
import com.ipoframe.ipocore.discovery.application.CompanyDiscoveryService;
import com.ipoframe.ipocore.shared.web.PageResponse;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/companies")
public class CompanyController {

    private final CompanyDiscoveryService service;

    public CompanyController(
        CompanyDiscoveryService service
    ) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<Company> search(
        @RequestParam(required = false) String q,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return service.search(q, page, size);
    }

    @GetMapping("/{id}")
    public CompanyDetails details(@PathVariable UUID id) {
        return service.details(id);
    }
}
