package com.ipoframe.ipocore.reference.api;

import com.ipoframe.ipocore.reference.api.dto.ReferenceStatusResponse;
import com.ipoframe.ipocore.reference.application.ReferenceStatusService;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
@RequestMapping("/api/v1/reference")
public class ReferenceStatusController {

    private final ReferenceStatusService service;

    public ReferenceStatusController(
            ReferenceStatusService service) {
        this.service = service;
    }

    @GetMapping("/status")
    public ReferenceStatusResponse getReferenceStatus() {

        return ReferenceStatusResponse.from(
            service.getStatus()
        );
    }
}
