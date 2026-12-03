package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import java.util.List;

/** Resilience decorator: consumers depend only on ports, never on Resilience4j types. */
@Component
public class CatalogResilientAdapter implements CatalogStatsLookup, ModificationLookup, ModificationsLookup {
    private final CatalogAdapterSelector client;

    public CatalogResilientAdapter(CatalogAdapterSelector client) { this.client = client; }

    @Override
    @CircuitBreaker(name = "catalog", fallbackMethod = "statsFallback")
    @Retry(name = "catalog")
    public CatalogStatsDto fetchStats() { return client.fetchStats(); }

    @Override
    @CircuitBreaker(name = "catalog", fallbackMethod = "modificationFallback")
    @Retry(name = "catalog")
    public ModificationDto fetchModification(long id) { return client.fetchModification(id); }

    @Override
    @CircuitBreaker(name = "catalog", fallbackMethod = "modificationsFallback")
    @Retry(name = "catalog")
    public List<ModificationDto> fetchModifications(long gameId) { return client.fetchModifications(gameId); }

    private CatalogStatsDto statsFallback(Throwable failure) throws Throwable { throw translate(failure); }
    private ModificationDto modificationFallback(long id, Throwable failure) throws Throwable { throw translate(failure); }
    private List<ModificationDto> modificationsFallback(long gameId, Throwable failure) throws Throwable { throw translate(failure); }

    private RuntimeException translate(Throwable failure) throws Throwable {
        if (failure instanceof CallNotPermittedException) {
            return new CatalogCircuitOpenException("Catalog circuit breaker is open; request was rejected", failure);
        }
        if (failure instanceof RuntimeException runtimeException) return runtimeException;
        throw failure;
    }
}
