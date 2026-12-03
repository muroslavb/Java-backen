package com.example.scheduler.service;

import com.example.common.dto.CatalogStatsDto;
import com.example.scheduler.client.CatalogStatsLookup;
import com.example.scheduler.entity.ModReportSnapshot;
import com.example.scheduler.repository.ModReportSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ModReportSnapshotService {

    private final ModReportSnapshotRepository snapshotRepository;
    private final CatalogStatsLookup catalogClient;
    private final Clock clock;

    @Transactional
    public boolean createSnapshot(String scope, String reportName) {
        LocalDate today = LocalDate.now(clock);
        if (snapshotRepository.existsBySnapshotDateAndScope(today, scope)) {
            log.info("Звіт {} за {} уже існує, пропускаємо", scope, today);
            return false;
        }

        CatalogStatsDto stats = catalogClient.fetchStats();

        ModReportSnapshot snapshot = new ModReportSnapshot();
        snapshot.setSnapshotDate(today);
        snapshot.setScope(scope);
        snapshot.setReportName(reportName);
        snapshot.setTotalMods(stats.totalMods());
        snapshot.setTotalGames(stats.totalGames());
        snapshot.setCreatedAt(LocalDateTime.now(clock));
        snapshotRepository.save(snapshot);

        log.info("Створено звіт {} за {}: модів {}, ігор {}",
                scope, today, snapshot.getTotalMods(), snapshot.getTotalGames());
        return true;
    }
}
