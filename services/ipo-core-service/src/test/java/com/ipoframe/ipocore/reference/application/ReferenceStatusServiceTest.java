package com.ipoframe.ipocore.reference.application;

import com.ipoframe.ipocore.reference.application.port.ReferenceStatusRepository;
import com.ipoframe.ipocore.reference.domain.ReferenceStatus;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReferenceStatusServiceTest {

    @Test
    void shouldReturnReferenceStatus() {

        ReferenceStatus expected = new ReferenceStatus(
            "test_database",
            "test_user",
            23,
            22,
            27,
            32
        );

        ReferenceStatusRepository repository =
            () -> expected;

        ReferenceStatusService service =
            new ReferenceStatusService(repository);

        ReferenceStatus actual = service.getStatus();

        assertEquals(expected, actual);
    }

    @Test
    void shouldSupportEmptyReferenceData() {

        ReferenceStatus expected = new ReferenceStatus(
            "test_database",
            "test_user",
            0,
            0,
            0,
            0
        );

        ReferenceStatusRepository repository =
            () -> expected;

        ReferenceStatusService service =
            new ReferenceStatusService(repository);

        ReferenceStatus actual = service.getStatus();

        assertEquals(0L, actual.countries());
        assertEquals(0L, actual.exchanges());
    }
}
