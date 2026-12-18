package com.ipoframe.ipocore.ingestion.api;

import com.ipoframe.ipocore.ingestion.application.RegistrationFilingService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@RestController
@RequestMapping("/internal/v1/ingestion")
public class InternalIngestionController {

    private final RegistrationFilingService service;
    private final String token;

    public InternalIngestionController(
        RegistrationFilingService service,
        @Value("${IPO_INGESTION_TOKEN:}") String token
    ) {
        this.service = service;
        this.token = token;
    }

    @PostMapping("/sec/filings")
    public Map<String, Object> persist(
        @RequestHeader(
            value = "X-Service-Token",
            required = false
        ) String provided,

        @Valid @RequestBody
        RegistrationFilingRequest request
    ) {

        if (token.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE
            );
        }

        if (provided == null ||
            !MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8)
            )) {

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED
            );
        }

        return Map.of(
            "id", service.persist(request),
            "status", "ACCEPTED"
        );
    }
}
