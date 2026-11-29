package com.example.report.controller;

import com.example.common.dto.ModReportDto;
import com.example.common.dto.ModificationDto;
import com.example.report.async.NotificationAsyncService;
import com.example.report.service.ModReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ModReportService reportService;
    private final NotificationAsyncService notificationService;

    @PostMapping("/api/reports")
    public ModReportDto buildReport(@RequestBody ModificationDto mod) {
        return reportService.buildReport(mod);
    }

    @PostMapping("/api/notifications/mod-created")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void modCreated(@RequestBody ModificationDto mod) {
        notificationService.sendModCreatedEmail(mod);
    }
}
