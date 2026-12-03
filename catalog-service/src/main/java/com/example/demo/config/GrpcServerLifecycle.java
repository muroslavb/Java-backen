package com.example.demo.config;

import com.example.demo.messaging.CatalogGrpcService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class GrpcServerLifecycle implements SmartLifecycle {
    private final boolean enabled;
    private final int port;
    private final CatalogGrpcService service;
    private volatile Server server;

    public GrpcServerLifecycle(CatalogGrpcService service,
            @Value("${app.catalog.grpc.enabled:false}") boolean enabled,
            @Value("${app.catalog.grpc.port:9090}") int port) {
        this.service = service; this.enabled = enabled; this.port = port;
    }
    @Override public synchronized void start() {
        if (!enabled || server != null) return;
        try { server = ServerBuilder.forPort(port).addService(service).build().start(); }
        catch (java.io.IOException e) { throw new IllegalStateException("Could not start catalog gRPC server on port " + port, e); }
    }
    @Override public synchronized void stop() {
        if (server != null) {
            Server active = server;
            server = null;
            active.shutdown();
            try {
                if (!active.awaitTermination(5, TimeUnit.SECONDS)) active.shutdownNow();
            } catch (InterruptedException e) {
                active.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    @Override public void stop(Runnable callback) { stop(); callback.run(); }
    @Override public boolean isRunning() { return server != null && !server.isShutdown(); }
    @Override public boolean isAutoStartup() { return true; }
    @Override public int getPhase() { return Integer.MAX_VALUE; }
}
