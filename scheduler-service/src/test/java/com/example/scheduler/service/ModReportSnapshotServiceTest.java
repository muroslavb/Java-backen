package com.example.scheduler.service;

import com.example.common.dto.CatalogStatsDto;
import com.example.scheduler.entity.ModReportSnapshot;
import com.example.scheduler.client.CatalogClient;
import com.example.scheduler.repository.ModReportSnapshotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModReportSnapshotServiceTest {

    @Mock
    private ModReportSnapshotRepository snapshotRepository;

    @Mock
    private CatalogClient catalogClient;

    private final List<ModReportSnapshot> store = new ArrayList<>();
    private ModReportSnapshotService service;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-11-09T10:00:00Z"), ZoneId.of("Europe/Kyiv"));
        lenient().when(snapshotRepository.existsBySnapshotDateAndScope(any(), any())).thenAnswer(invocation ->
                store.stream().anyMatch(s -> s.getSnapshotDate().equals(invocation.getArgument(0))
                        && s.getScope().equals(invocation.getArgument(1))));
        lenient().when(snapshotRepository.save(any(ModReportSnapshot.class))).thenAnswer(invocation -> {
            ModReportSnapshot snapshot = invocation.getArgument(0);
            store.add(snapshot);
            return snapshot;
        });
        lenient().when(catalogClient.fetchStats()).thenReturn(new CatalogStatsDto(5L, 2L));
        service = new ModReportSnapshotService(snapshotRepository, catalogClient, clock);
    }

    @Test
    void secondRunRightAfterFirst_changesNothing() {
        boolean first = service.createSnapshot("DAILY", "digest");
        List<ModReportSnapshot> afterFirst = List.copyOf(store);
        boolean second = service.createSnapshot("DAILY", "digest");

        assertTrue(first);
        assertFalse(second);
        assertEquals(1, store.size());
        assertEquals(afterFirst, store);
    }

    @Test
    void snapshotContainsCountsAndDateInConfiguredZone() {
        service.createSnapshot("DAILY", "digest");

        ModReportSnapshot snapshot = store.get(0);
        assertEquals(LocalDate.of(2026, 11, 9), snapshot.getSnapshotDate());
        assertEquals(5L, snapshot.getTotalMods());
        assertEquals(2L, snapshot.getTotalGames());
        assertEquals("digest", snapshot.getReportName());
    }

    @Test
    void existingSnapshot_doesNotCallCatalogService() {
        service.createSnapshot("DAILY", "digest");
        service.createSnapshot("DAILY", "digest");

        verify(catalogClient, times(1)).fetchStats();
    }

    @Test
    void catalogUnavailable_noSnapshotIsStoredAndErrorPropagates() {
        when(catalogClient.fetchStats()).thenThrow(new IllegalStateException("catalog down"));

        assertThrows(IllegalStateException.class, () -> service.createSnapshot("DAILY", "digest"));

        assertEquals(0, store.size());
    }

    @Test
    void differentScopeSameDay_isSeparateReport() {
        service.createSnapshot("DAILY", "digest");
        service.createSnapshot("WEEKLY", "digest");

        assertEquals(2, store.size());
    }
}
