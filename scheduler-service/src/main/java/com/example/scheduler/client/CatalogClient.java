package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import org.springframework.web.client.RestClient;

/** Backwards-compatible direct client retained for existing callers and tests. */
@Deprecated
public class CatalogClient implements CatalogStatsLookup {
    private final RestClient restClient;
    public CatalogClient(RestClient catalogServiceRestClient) { this.restClient = catalogServiceRestClient; }
    @Override public CatalogStatsDto fetchStats() {
        CatalogStatsDto stats = restClient.get().uri("/api/stats").retrieve().body(CatalogStatsDto.class);
        if (stats == null) throw new IllegalStateException("Каталог повернув порожню статистику");
        return stats;
    }
}
