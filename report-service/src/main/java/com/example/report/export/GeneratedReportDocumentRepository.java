package com.example.report.export;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GeneratedReportDocumentRepository extends JpaRepository<GeneratedReportDocument, String> {
    @Modifying
    @Query(value = "INSERT INTO generated_report_documents (idempotency_key, content) VALUES (:key, :content) " +
            "ON CONFLICT (idempotency_key) DO NOTHING", nativeQuery = true)
    int insertIfAbsent(@Param("key") String key, @Param("content") byte[] content);
}
