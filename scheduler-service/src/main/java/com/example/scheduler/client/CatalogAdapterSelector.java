package com.example.scheduler.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class CatalogAdapterSelector {
    private final CatalogHttpAdapter http;
    private final CatalogGrpcAdapter grpc;
    private final Object selected;
    public CatalogAdapterSelector(@Value("${app.catalog-service.adapter:http}") String adapter,
                                  CatalogHttpAdapter http, CatalogGrpcAdapter grpc) {
        this.http = http; this.grpc = grpc;
        this.selected = switch (adapter.toLowerCase(Locale.ROOT)) {
            case "http" -> http;
            case "grpc" -> grpc;
            default -> throw new IllegalArgumentException("Unknown app.catalog-service.adapter: " + adapter + ". Expected http or grpc");
        };
    }
    public com.example.common.dto.CatalogStatsDto fetchStats() {
        return selected == http ? http.fetchStats() : grpc.fetchStats();
    }
    public com.example.common.dto.ModificationDto fetchModification(long id) {
        return selected == http ? http.fetchModification(id) : grpc.fetchModification(id);
    }
    public java.util.List<com.example.common.dto.ModificationDto> fetchModifications(long gameId) {
        return selected == http ? http.fetchModifications(gameId) : grpc.fetchModifications(gameId);
    }
}
