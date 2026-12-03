package com.example.report.export;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "generated_report_documents")
@Getter
@Setter
@NoArgsConstructor
public class GeneratedReportDocument {
    @Id
    @Column(name = "idempotency_key", length = 80)
    private String idempotencyKey;

    @Column(name = "content", nullable = false, columnDefinition = "BYTEA")
    private byte[] content;
}
