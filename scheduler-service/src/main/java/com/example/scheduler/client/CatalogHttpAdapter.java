package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import java.util.List;

public class CatalogHttpAdapter {
    private final CatalogHttpApi api;

    public CatalogHttpAdapter(CatalogHttpApi api) { this.api = api; }

    public CatalogStatsDto fetchStats() { return call(api::fetchStats); }
    public ModificationDto fetchModification(long id) { return call(() -> api.fetchModification(id)); }
    public List<ModificationDto> fetchModifications(long gameId) { return call(() -> api.fetchModifications(gameId)); }

    private <T> T call(java.util.concurrent.Callable<T> operation) {
        try {
            T result = operation.call();
            if (result == null) throw new IllegalStateException("Catalog returned an empty response");
            return result;
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().value() == 404) throw new CatalogNotFoundException("Catalog item not found");
            if (e.getStatusCode().is5xxServerError()) throw new CatalogTransientException("Catalog returned a server error", e);
            throw new CatalogUnavailableException("Catalog HTTP request failed", e);
        } catch (ResourceAccessException e) {
            throw new CatalogTransientException("Catalog HTTP request timed out or is unavailable", e);
        } catch (CatalogNotFoundException | CatalogUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new CatalogUnavailableException("Catalog HTTP request failed", e);
        }
    }
}
