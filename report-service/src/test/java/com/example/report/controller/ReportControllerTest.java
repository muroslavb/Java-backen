package com.example.report.controller;

import com.example.common.dto.ModReportDto;
import com.example.common.dto.ModificationDto;
import com.example.report.async.NotificationAsyncService;
import com.example.report.exception.AsyncExceptionAdvice;
import com.example.report.exception.ReportTimeoutException;
import com.example.report.service.ModReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private static final String MOD_JSON = "{\"id\":1,\"gameId\":1,\"name\":\"Test mod\",\"version\":\"1.0\"}";

    @Mock
    private ModReportService reportService;

    @Mock
    private NotificationAsyncService notificationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportController(reportService, notificationService))
                .setControllerAdvice(new AsyncExceptionAdvice())
                .build();
    }

    @Test
    void report_success_returns200() throws Exception {
        when(reportService.buildReport(any(ModificationDto.class)))
                .thenReturn(new ModReportDto(1L, "Test mod", true, 10, 4.5, 7, false));

        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(MOD_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void notification_isAcceptedImmediately() throws Exception {
        mockMvc.perform(post("/api/notifications/mod-created").contentType(MediaType.APPLICATION_JSON).content(MOD_JSON))
                .andExpect(status().isAccepted());

        verify(notificationService).sendModCreatedEmail(any(ModificationDto.class));
    }

    @Test
    void rejectedTask_returns503WithRetryHintInsteadOf500() throws Exception {
        when(reportService.buildReport(any(ModificationDto.class)))
                .thenThrow(new TaskRejectedException("executor is full"));

        MvcResult result = mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(MOD_JSON))
                .andExpect(status().isServiceUnavailable())
                .andExpect(header().string("Retry-After", "5"))
                .andReturn();

        assertTrue(result.getResponse().getContentAsString(StandardCharsets.UTF_8).contains("спробуйте пізніше"));
    }

    @Test
    void rejectedNotification_returns503() throws Exception {
        doThrow(new TaskRejectedException("executor is full")).when(notificationService).sendModCreatedEmail(any());

        mockMvc.perform(post("/api/notifications/mod-created").contentType(MediaType.APPLICATION_JSON).content(MOD_JSON))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void reportTimeout_returns504() throws Exception {
        when(reportService.buildReport(any(ModificationDto.class))).thenThrow(new ReportTimeoutException("timeout"));

        mockMvc.perform(post("/api/reports").contentType(MediaType.APPLICATION_JSON).content(MOD_JSON))
                .andExpect(status().isGatewayTimeout());
    }
}
