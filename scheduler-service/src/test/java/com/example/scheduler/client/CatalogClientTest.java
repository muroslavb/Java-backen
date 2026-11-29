package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CatalogClientTest {

    private MockRestServiceServer server;
    private CatalogClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://catalog-service");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new CatalogClient(builder.build());
    }

    @Test
    void fetchStats_success_returnsCounts() {
        server.expect(requestTo("http://catalog-service/api/stats"))
                .andRespond(withSuccess("{\"totalMods\":7,\"totalGames\":3}", MediaType.APPLICATION_JSON));

        CatalogStatsDto stats = client.fetchStats();

        assertEquals(7L, stats.totalMods());
        assertEquals(3L, stats.totalGames());
        server.verify();
    }

    @Test
    void fetchStats_catalogError_propagatesSoJobFailurePolicyCanApply() {
        server.expect(requestTo("http://catalog-service/api/stats"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThrows(RestClientException.class, () -> client.fetchStats());
    }
}
