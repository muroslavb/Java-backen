package com.example.report.controller;

import com.example.common.dto.ModReportDto;
import com.example.report.entity.ModReportRecord;
import com.example.report.entity.SentNotification;
import com.example.report.repository.ModReportRecordRepository;
import com.example.report.repository.SentNotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ModReportRecordRepository reportRepository;

    @Mock
    private SentNotificationRepository notificationRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportController(reportRepository, notificationRepository))
                .build();
    }

    @Test
    void getReport_existing_returnsStoredResult() throws Exception {
        ModReportRecord record = new ModReportRecord();
        record.apply(new ModReportDto(1L, "Test mod", true, 10, 4.5, 7, false));
        when(reportRepository.findByModId(1L)).thenReturn(Optional.of(record));

        MvcResult result = mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andReturn();

        assertTrue(result.getResponse().getContentAsString(StandardCharsets.UTF_8).contains("Test mod"));
    }

    @Test
    void getReport_notGeneratedYet_returns404() throws Exception {
        when(reportRepository.findByModId(5L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reports/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getNotifications_returnsStoredNotifications() throws Exception {
        SentNotification notification = new SentNotification();
        notification.setModId(1L);
        notification.setRecipient("author1");
        notification.setSubject("Мод створено");
        notification.setSentAt(LocalDateTime.of(2026, 11, 9, 10, 0));
        when(notificationRepository.findAllByOrderBySentAtDesc()).thenReturn(List.of(notification));

        MvcResult result = mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andReturn();

        assertTrue(result.getResponse().getContentAsString(StandardCharsets.UTF_8).contains("author1"));
    }
}
