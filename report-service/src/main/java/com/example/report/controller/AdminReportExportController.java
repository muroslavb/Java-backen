package com.example.report.controller;

import com.example.report.export.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportExportController {
    private final ReportExportService exports;

    @GetMapping(value = "/api/admin/reports.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf() {
        return attachment(exports.adminPdf(), MediaType.APPLICATION_PDF, "catalog-reports.pdf");
    }

    @GetMapping(value = "/api/admin/reports.csv", produces = "text/csv")
    public ResponseEntity<byte[]> csv() {
        return attachment(exports.adminCsv(), new MediaType("text", "csv", StandardCharsets.UTF_8),
                "catalog-reports.csv");
    }

    private static ResponseEntity<byte[]> attachment(byte[] bytes, MediaType type, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(type);
        headers.setContentLength(bytes.length);
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(bytes);
    }
}
