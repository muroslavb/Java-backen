package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;

public interface CatalogStatsLookup {
    CatalogStatsDto fetchStats();
}
