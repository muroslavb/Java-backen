package com.example.scheduler.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class CatalogAdapterSelector implements CatalogStatsLookup, ModificationLookup, ModificationsLookup {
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
    public <T> T selected(Class<T> port) { return port.cast(selected); }
    private CatalogHttpAdapter http() { return selected == http ? http : null; }
    private CatalogGrpcAdapter grpc() { return selected == grpc ? grpc : null; }
    @Override public com.example.common.dto.CatalogStatsDto fetchStats() {
        return http() != null ? http().fetchStats() : grpc().fetchStats();
    }
    @Override public com.example.common.dto.ModificationDto fetchModification(long id) {
        return http() != null ? http().fetchModification(id) : grpc().fetchModification(id);
    }
    @Override public java.util.List<com.example.common.dto.ModificationDto> fetchModifications(long gameId) {
        return http() != null ? http().fetchModifications(gameId) : grpc().fetchModifications(gameId);
    }
}
