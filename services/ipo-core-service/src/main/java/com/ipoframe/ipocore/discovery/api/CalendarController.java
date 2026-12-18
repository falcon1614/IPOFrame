package com.ipoframe.ipocore.discovery.api;

import com.ipoframe.ipocore.discovery.application.CalendarDiscoveryService;
import com.ipoframe.ipocore.discovery.application.CalendarDiscoveryService.CalendarResponse;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/calendar")
public class CalendarController {

    private final CalendarDiscoveryService service;

    public CalendarController(
        CalendarDiscoveryService service
    ) {
        this.service = service;
    }

    @GetMapping
    public CalendarResponse calendar(
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,

        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to,

        @RequestParam(defaultValue = "UTC")
        String timezone,

        @RequestParam(defaultValue = "0") int page,

        @RequestParam(defaultValue = "100") int size
    ) {
        return service.calendar(
            from, to, timezone, page, size
        );
    }
}
