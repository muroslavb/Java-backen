package com.example.scheduler.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.web.client.support.RestClientAdapter;
import com.example.scheduler.client.CatalogHttpApi;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient catalogServiceRestClient(
            @Value("${app.catalog-service.base-url}") String baseUrl,
            @Value("${app.catalog-service.connect-timeout-ms:2000}") long connectTimeoutMs,
            @Value("${app.catalog-service.read-timeout-ms:5000}") long readTimeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @Bean
    public CatalogHttpApi catalogHttpApi(RestClient catalogServiceRestClient) {
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(catalogServiceRestClient))
                .build().createClient(CatalogHttpApi.class);
    }
}
