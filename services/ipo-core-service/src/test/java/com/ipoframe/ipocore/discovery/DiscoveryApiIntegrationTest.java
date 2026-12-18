package com.ipoframe.ipocore.discovery;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "server.address=127.0.0.1"
)
class DiscoveryApiIntegrationTest {

    @LocalServerPort
    private int port;

    private final HttpClient client =
        HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private HttpResponse<String> get(String path)
            throws Exception {

        var request = HttpRequest.newBuilder()
            .uri(URI.create(
                "http://127.0.0.1:" + port + path
            ))
            .timeout(Duration.ofSeconds(10))
            .GET()
            .build();

        return client.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );
    }

    @Test
    void shouldReturnCountries() throws Exception {
        var response = get("/api/v1/countries");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("India"));
    }

    @Test
    void shouldReturnCurrencies() throws Exception {
        var response = get("/api/v1/currencies");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("INR"));
    }

    @Test
    void shouldReturnExchanges() throws Exception {
        var response = get(
            "/api/v1/exchanges?country=IN"
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("XNSE"));
    }

    @Test
    void shouldReturnPaginatedIpos() throws Exception {
        var response = get("/api/v1/ipos?size=10");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("content"));
        assertTrue(response.body().contains("totalElements"));
    }

    @Test
    void shouldFilterUpcomingIpos() throws Exception {
        assertEquals(
            200,
            get("/api/v1/ipos/upcoming?country=IN")
                .statusCode()
        );
    }

    @Test
    void shouldFilterOpenIpos() throws Exception {
        assertEquals(
            200,
            get("/api/v1/ipos/open?exchange=XNSE")
                .statusCode()
        );
    }

    @Test
    void shouldRejectInvalidPageSize() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos?size=1000").statusCode()
        );
    }

    @Test
    void shouldRejectNegativePage() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos?page=-1").statusCode()
        );
    }

    @Test
    void shouldRejectInvalidStatus() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos?status=INVALID")
                .statusCode()
        );
    }

    @Test
    void shouldRejectInvalidCountry() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos?country=INDIA")
                .statusCode()
        );
    }

    @Test
    void shouldRejectInvalidExchange() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos?exchange=INVALID")
                .statusCode()
        );
    }

    @Test
    void shouldReturn404ForUnknownIpo() throws Exception {
        assertEquals(
            404,
            get("/api/v1/ipos/" + UUID.randomUUID())
                .statusCode()
        );
    }

    @Test
    void shouldReturn400ForInvalidUuid() throws Exception {
        assertEquals(
            400,
            get("/api/v1/ipos/invalid-uuid")
                .statusCode()
        );
    }

    @Test
    void shouldReturnCompanySearch() throws Exception {
        var response = get(
            "/api/v1/companies?q=example"
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("content"));
    }

    @Test
    void shouldReturn404ForUnknownCompany()
            throws Exception {

        assertEquals(
            404,
            get("/api/v1/companies/" + UUID.randomUUID())
                .statusCode()
        );
    }

    @Test
    void shouldReturnCalendar() throws Exception {
        var response = get(
            "/api/v1/calendar"
            + "?from=2026-12-01&to=2027-01-01"
            + "&timezone=Asia%2FKolkata"
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("timedEvents"));
        assertTrue(response.body().contains("dateOnlyEvents"));
    }

    @Test
    void shouldRejectInvalidCalendarRange()
            throws Exception {

        assertEquals(
            400,
            get("/api/v1/calendar"
                + "?from=2027-01-01&to=2026-01-01")
                .statusCode()
        );
    }

    @Test
    void shouldRejectInvalidTimezone() throws Exception {
        assertEquals(
            400,
            get("/api/v1/calendar"
                + "?from=2026-12-01&to=2027-01-01"
                + "&timezone=Invalid")
                .statusCode()
        );
    }

    @Test
    void shouldReturnStatistics() throws Exception {
        var response = get("/api/v1/statistics");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("upcoming"));
        assertTrue(response.body().contains("open"));
    }

    @Test
    void shouldReturn404ForUnknownIpoListings()
            throws Exception {

        assertEquals(
            404,
            get("/api/v1/ipos/"
                + UUID.randomUUID() + "/listings")
                .statusCode()
        );
    }
}
