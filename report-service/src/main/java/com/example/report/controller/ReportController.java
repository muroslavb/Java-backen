package com.example.report.controller;

import com.example.common.dto.ModReportDto;
import com.example.report.entity.ModReportRecord;
import com.example.report.entity.SentNotification;
import com.example.report.repository.ModReportRecordRepository;
import com.example.report.repository.SentNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ModReportRecordRepository reportRepository;
    private final SentNotificationRepository notificationRepository;

    @GetMapping("/api/reports/{modId}")
    public ModReportDto getReport(@PathVariable Long modId) {
        return reportRepository.findByModId(modId)
                .map(ModReportRecord::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Звіт ще не сформовано"));
    }

    @GetMapping("/api/notifications")
    public List<SentNotification> getNotifications() {
        return notificationRepository.findAllByOrderBySentAtDesc();
    }
}
