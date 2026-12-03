package com.example.report.export;

import com.example.report.entity.ModReportRecord;
import com.example.report.repository.ModReportRecordRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportExportService {
    private final ModReportRecordRepository reports;
    private final GeneratedReportDocumentRepository documents;
    private final ReportPdfRenderer renderer;
    private final int maxRecords;

    public ReportExportService(ModReportRecordRepository reports, GeneratedReportDocumentRepository documents,
                               ReportPdfRenderer renderer,
                               @Value("${app.reporting.max-records:5000}") int maxRecords) {
        this.reports = reports;
        this.documents = documents;
        this.renderer = renderer;
        this.maxRecords = maxRecords;
    }

    @Transactional
    public byte[] modificationPdf(long modId) {
        ModReportRecord record = reports.findByModId(modId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Звіт для моду ще не сформовано"));
        List<ReportExportItem> rows = List.of(ReportExportItem.from(record));
        return cachedPdf(rows, "Підтвердження звіту для моду " + modId);
    }

    @Transactional
    public byte[] adminPdf() {
        List<ReportExportItem> rows = boundedRows();
        return cachedPdf(rows, "Адміністративний звіт каталогу");
    }

    @Transactional(readOnly = true)
    public byte[] adminCsv() {
        List<ReportExportItem> rows = boundedRows();
        StringBuilder csv = new StringBuilder("modId,modName,pdfGenerated,pdfSizeBytes,rating,ratingVotes,degraded,createdAt\r\n");
        for (ReportExportItem row : rows) {
            csv.append(row.modId()).append(',')
                    .append(csvCell(row.modName())).append(',')
                    .append(row.pdfGenerated()).append(',')
                    .append(row.pdfSizeBytes()).append(',')
                    .append(row.rating() == null ? "" : row.rating()).append(',')
                    .append(row.ratingVotes() == null ? "" : row.ratingVotes()).append(',')
                    .append(row.degraded()).append(',')
                    .append(csvCell(row.createdAt() == null ? "" : row.createdAt().toString())).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private List<ReportExportItem> boundedRows() {
        if (reports.count() > maxRecords) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "Звіт містить більше записів, ніж дозволяє ліміт " + maxRecords);
        }
        return reports.findAllByOrderByCreatedAtDesc().stream().map(ReportExportItem::from).toList();
    }

    private byte[] cachedPdf(List<ReportExportItem> rows, String title) {
        String canonical = title + "\n" + rows.stream().map(ReportExportItem::toString).collect(Collectors.joining("\n"));
        String key = "report-pdf:" + sha256(canonical);
        return documents.findById(key).map(GeneratedReportDocument::getContent).orElseGet(() -> {
            byte[] rendered = renderer.render(rows, title);
            documents.insertIfAbsent(key, rendered);
            return documents.findById(key).orElseThrow().getContent();
        });
    }

    private static String csvCell(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
