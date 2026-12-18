package com.ipoframe.ipocore.ingestion;

import com.ipoframe.ipocore.ingestion.api.RegistrationFilingRequest;
import com.ipoframe.ipocore.ingestion.application.RegistrationFilingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.NONE
)
@Transactional
class RegistrationFilingServiceTest {

    @Autowired
    RegistrationFilingService service;

    private RegistrationFilingRequest request() {

        String cik = "0000000001";

        String accession = "0000000001-26-"
            + String.format(
                "%06d",
                Math.floorMod(
                    UUID.randomUUID().hashCode(),
                    1000000
                )
            );

        return new RegistrationFilingRequest(
            accession,
            "IPOFrame Registration Test",
            cik,
            "S-1",
            LocalDate.now().minusDays(1),
            "https://www.sec.gov/Archives/edgar/data/1/"
                + accession.replace("-", "")
                + "/registration.htm",
            "a".repeat(64)
        );
    }

    @Test
    void shouldPersistRegistration() {
        assertNotNull(service.persist(request()));
    }

    @Test
    void shouldBeIdempotent() {

        var request = request();

        var first = service.persist(request);
        var second = service.persist(request);

        assertEquals(first, second);
    }

    @Test
    void shouldRejectUnofficialSourceUrl() {

        var original = request();

        var invalid = new RegistrationFilingRequest(
            original.externalRecordId(),
            original.companyName(),
            original.cik(),
            original.filingType(),
            original.filingDate(),
            "https://example.com/filing",
            original.rawContentHash()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.persist(invalid)
        );
    }
}
