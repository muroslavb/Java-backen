package com.example.demo.messaging;

import com.example.common.grpc.*;
import com.example.demo.mapper.ModificationMapper;
import com.example.demo.repository.ModificationRepository;
import com.example.demo.service.CatalogStatsService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogGrpcService extends CatalogQueryServiceGrpc.CatalogQueryServiceImplBase {
    private final CatalogStatsService stats;
    private final ModificationRepository modifications;
    private final ModificationMapper mapper;

    @Override public void getStats(Empty request, StreamObserver<CatalogStats> observer) {
        var result = stats.getStats();
        observer.onNext(CatalogStats.newBuilder().setTotalMods(result.totalMods()).setTotalGames(result.totalGames()).build());
        observer.onCompleted();
    }

    @Override public void getModification(ModificationRequest request, StreamObserver<com.example.common.grpc.Modification> observer) {
        modifications.findById(request.getId()).ifPresentOrElse(mod -> {
            observer.onNext(toProto(mod)); observer.onCompleted();
        }, () -> observer.onError(Status.NOT_FOUND.withDescription("Modification not found").asRuntimeException()));
    }

    @Override public void listModifications(ModificationListRequest request, StreamObserver<ModificationList> observer) {
        var items = modifications.findAllByGame_Id(request.getGameId()).stream().map(m -> toProto(mapper.toDto(m))).toList();
        observer.onNext(ModificationList.newBuilder().addAllItems(items).build());
        observer.onCompleted();
    }

    private com.example.common.grpc.Modification toProto(com.example.demo.entity.Modification mod) {
        return toProto(mapper.toDto(mod));
    }
    private static com.example.common.grpc.Modification toProto(com.example.common.dto.ModificationDto dto) {
        return com.example.common.grpc.Modification.newBuilder().setId(dto.getId()).setGameId(dto.getGameId())
                .setName(dto.getName() == null ? "" : dto.getName())
                .setDescription(dto.getDescription() == null ? "" : dto.getDescription())
                .setVersion(dto.getVersion() == null ? "" : dto.getVersion())
                .setAuthorUsername(dto.getAuthorUsername() == null ? "" : dto.getAuthorUsername()).build();
    }
}
