package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CatalogClient {

    private final RestClient restClient;

    public CatalogClient(RestClient catalogServiceRestClient) {
        this.restClient = catalogServiceRestClient;
    }

    public CatalogStatsDto fetchStats() {
        CatalogStatsDto stats = restClient.get()
                .uri("/api/stats")
                .retrieve()
                .body(CatalogStatsDto.class);
        if (stats == null) {
            throw new IllegalStateException("Каталог повернув порожню статистику");
        }
        return stats;
    }
}
