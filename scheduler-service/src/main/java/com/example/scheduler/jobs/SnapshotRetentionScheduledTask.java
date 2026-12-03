package com.example.scheduler.jobs;

import com.example.scheduler.service.SnapshotCleanupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import net.javacrumbs.shedlock.core.LockAssert;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SnapshotRetentionScheduledTask {
    private final SnapshotCleanupService cleanupService;
    @Value("${app.instance-id:local}") private String instanceId;

    @Scheduled(fixedDelayString = "${app.scheduler.locked-cleanup-delay-ms:15000}")
    @SchedulerLock(name = "mod-report-snapshot-retention", lockAtMostFor = "PT1M", lockAtLeastFor = "PT10S")
    public void cleanupExpiredSnapshots() {
        LockAssert.assertLocked();
        log.info("ShedLock-protected snapshot cleanup started on instance {}", instanceId);
        cleanupService.deleteExpired(90);
    }
}
