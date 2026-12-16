package com.ipoframe.ipocore.reference.application;

import com.ipoframe.ipocore.reference.application.port.ReferenceStatusRepository;
import com.ipoframe.ipocore.reference.domain.ReferenceStatus;

import org.springframework.stereotype.Service;

@Service
public class ReferenceStatusService {

    private final ReferenceStatusRepository repository;

    public ReferenceStatusService(
            ReferenceStatusRepository repository) {
        this.repository = repository;
    }

    public ReferenceStatus getStatus() {
        return repository.getStatus();
    }
}
