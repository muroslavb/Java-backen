package com.example.scheduler.config;

import com.example.scheduler.client.CatalogGrpcAdapter;
import com.example.scheduler.client.CatalogHttpAdapter;
import com.example.scheduler.client.CatalogHttpApi;
import io.grpc.ManagedChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CatalogAdapterConfig {
    @Bean CatalogHttpAdapter catalogHttpAdapter(CatalogHttpApi api) { return new CatalogHttpAdapter(api); }
    @Bean CatalogGrpcAdapter catalogGrpcAdapter(ManagedChannel channel,
            @Value("${app.catalog-service.grpc.deadline-ms}") long deadlineMs) {
        return new CatalogGrpcAdapter(channel, deadlineMs);
    }
}
