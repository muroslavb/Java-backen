package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import com.example.common.grpc.CatalogQueryServiceGrpc;
import com.example.common.grpc.Empty;
import com.example.common.grpc.ModificationListRequest;
import com.example.common.grpc.ModificationRequest;
import io.grpc.ManagedChannel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.beans.factory.annotation.Value;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class CatalogGrpcAdapter {
    private final CatalogQueryServiceGrpc.CatalogQueryServiceBlockingStub stub;
    private final long deadlineMs;

    public CatalogGrpcAdapter(ManagedChannel catalogChannel,
                              @Value("${app.catalog-service.grpc.deadline-ms}") long deadlineMs) {
        this.stub = CatalogQueryServiceGrpc.newBlockingStub(catalogChannel);
        this.deadlineMs = deadlineMs;
    }

    public CatalogStatsDto fetchStats() {
        return call(() -> {
            var response = stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS).getStats(Empty.getDefaultInstance());
            return new CatalogStatsDto(response.getTotalMods(), response.getTotalGames());
        });
    }

    public ModificationDto fetchModification(long id) {
        return call(() -> toDto(stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                .getModification(ModificationRequest.newBuilder().setId(id).build())));
    }

    public List<ModificationDto> fetchModifications(long gameId) {
        return call(() -> stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                .listModifications(ModificationListRequest.newBuilder().setGameId(gameId).build())
                .getItemsList().stream().map(CatalogGrpcAdapter::toDto).toList());
    }

    private static ModificationDto toDto(com.example.common.grpc.Modification source) {
        ModificationDto dto = new ModificationDto();
        dto.setId(source.getId()); dto.setGameId(source.getGameId()); dto.setName(source.getName());
        dto.setDescription(source.getDescription()); dto.setVersion(source.getVersion());
        dto.setAuthorUsername(source.getAuthorUsername());
        return dto;
    }

    private <T> T call(java.util.concurrent.Callable<T> action) {
        try { return action.call(); }
        catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) throw new CatalogNotFoundException("Catalog item not found");
            if (e.getStatus().getCode() == Status.Code.UNAVAILABLE || e.getStatus().getCode() == Status.Code.DEADLINE_EXCEEDED) {
                throw new CatalogTransientException("Catalog gRPC endpoint is unavailable or exceeded its deadline", e);
            }
            throw new CatalogUnavailableException("Catalog gRPC request failed", e);
        } catch (Exception e) { throw new CatalogUnavailableException("Catalog gRPC request failed", e); }
    }
}
