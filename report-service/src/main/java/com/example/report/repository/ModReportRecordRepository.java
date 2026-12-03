package com.example.report.repository;

import com.example.report.entity.ModReportRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface ModReportRecordRepository extends JpaRepository<ModReportRecord, Long> {

    Optional<ModReportRecord> findByModId(Long modId);

    List<ModReportRecord> findAllByOrderByCreatedAtDesc();

    @Modifying
    @Query("delete from ModReportRecord r where r.modId = :modId")
    int deleteByModId(@Param("modId") Long modId);
}
