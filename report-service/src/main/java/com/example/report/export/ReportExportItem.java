package com.example.report.export;

import com.example.report.entity.ModReportRecord;

import java.time.LocalDateTime;

public record ReportExportItem(Long modId, String modName, boolean pdfGenerated, int pdfSizeBytes,
                               Double rating, Integer ratingVotes, boolean degraded, LocalDateTime createdAt) {
    public static ReportExportItem from(ModReportRecord record) {
        return new ReportExportItem(record.getModId(), record.getModName(), record.isPdfGenerated(),
                record.getPdfSizeBytes(), record.getRating(), record.getRatingVotes(), record.isDegraded(),
                record.getCreatedAt());
    }
}
