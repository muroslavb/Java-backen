package com.example.demo.client;

import com.example.common.dto.ModReportDto;
import com.example.common.dto.ModificationDto;
import com.example.demo.exception.ReportTimeoutException;
import com.example.demo.exception.ServiceBusyException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class ReportServiceClient {

    private final RestClient restClient;

    public ReportServiceClient(RestClient reportServiceRestClient) {
        this.restClient = reportServiceRestClient;
    }

    public ModReportDto buildReport(ModificationDto mod) {
        try {
            return restClient.post()
                    .uri("/api/reports")
                    .body(mod)
                    .retrieve()
                    .body(ModReportDto.class);
        } catch (HttpServerErrorException.ServiceUnavailable ex) {
            throw new ServiceBusyException("Сервіс звітів перевантажений, спробуйте пізніше");
        } catch (HttpServerErrorException.GatewayTimeout ex) {
            throw new ReportTimeoutException("Сервіс звітів не встиг сформувати звіт");
        } catch (ResourceAccessException ex) {
            throw new ReportTimeoutException("Сервіс звітів недоступний або не відповів вчасно");
        }
    }

    public void notifyModCreated(ModificationDto mod) {
        restClient.post()
                .uri("/api/notifications/mod-created")
                .body(mod)
                .retrieve()
                .toBodilessEntity();
    }
}
