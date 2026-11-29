package com.example.report.entity;

import com.example.common.dto.ModReportDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "mod_reports")
@Data
public class ModReportRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mod_id", nullable = false, unique = true)
    private Long modId;

    @Column(name = "mod_name")
    private String modName;

    @Column(name = "pdf_generated", nullable = false)
    private boolean pdfGenerated;

    @Column(name = "pdf_size_bytes", nullable = false)
    private int pdfSizeBytes;

    private Double rating;

    @Column(name = "rating_votes")
    private Integer ratingVotes;

    @Column(nullable = false)
    private boolean degraded;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public void apply(ModReportDto report) {
        this.modId = report.modId();
        this.modName = report.modName();
        this.pdfGenerated = report.pdfGenerated();
        this.pdfSizeBytes = report.pdfSizeBytes();
        this.rating = report.rating();
        this.ratingVotes = report.ratingVotes();
        this.degraded = report.degraded();
    }

    public ModReportDto toDto() {
        return new ModReportDto(modId, modName, pdfGenerated, pdfSizeBytes, rating, ratingVotes, degraded);
    }
}
