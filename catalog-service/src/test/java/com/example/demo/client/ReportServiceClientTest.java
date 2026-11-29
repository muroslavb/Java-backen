package com.example.demo.client;

import com.example.common.dto.ModReportDto;
import com.example.common.dto.ModificationDto;
import com.example.demo.exception.ReportTimeoutException;
import com.example.demo.exception.ServiceBusyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ReportServiceClientTest {

    private MockRestServiceServer server;
    private ReportServiceClient client;
    private ModificationDto mod;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://report-service");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new ReportServiceClient(builder.build());
        mod = new ModificationDto();
        mod.setId(1L);
        mod.setName("Test mod");
    }

    @Test
    void buildReport_success_returnsReportFromReportService() {
        server.expect(requestTo("http://report-service/api/reports"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"modId\":1,\"modName\":\"Test mod\",\"pdfGenerated\":true,\"pdfSizeBytes\":10,"
                                + "\"rating\":4.5,\"ratingVotes\":7,\"degraded\":false}",
                        MediaType.APPLICATION_JSON));

        ModReportDto report = client.buildReport(mod);

        assertEquals(1L, report.modId());
        assertEquals(4.5, report.rating());
        assertFalse(report.degraded());
        server.verify();
    }

    @Test
    void buildReport_serviceUnavailable_isMappedToServiceBusyException() {
        server.expect(requestTo("http://report-service/api/reports"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(ServiceBusyException.class, () -> client.buildReport(mod));
    }

    @Test
    void buildReport_gatewayTimeout_isMappedToReportTimeoutException() {
        server.expect(requestTo("http://report-service/api/reports"))
                .andRespond(withStatus(HttpStatus.GATEWAY_TIMEOUT));

        assertThrows(ReportTimeoutException.class, () -> client.buildReport(mod));
    }

    @Test
    void buildReport_connectionProblem_isMappedToReportTimeoutException() {
        server.expect(requestTo("http://report-service/api/reports"))
                .andRespond(request -> {
                    throw new IOException("connection refused");
                });

        assertThrows(ReportTimeoutException.class, () -> client.buildReport(mod));
    }

    @Test
    void notifyModCreated_success_sendsPostToNotificationEndpoint() {
        server.expect(requestTo("http://report-service/api/notifications/mod-created"))
                .andRespond(withStatus(HttpStatus.ACCEPTED));

        client.notifyModCreated(mod);

        server.verify();
    }

    @Test
    void notifyModCreated_serverError_propagatesForCallerToHandle() {
        server.expect(requestTo("http://report-service/api/notifications/mod-created"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThrows(HttpServerErrorException.class, () -> client.notifyModCreated(mod));
    }
}
