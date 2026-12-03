package com.example.scheduler.controller;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import com.example.scheduler.client.CatalogStatsLookup;
import com.example.scheduler.client.ModificationLookup;
import com.example.scheduler.client.ModificationsLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogProxyController {
    private final CatalogStatsLookup stats;
    private final ModificationLookup modification;
    private final ModificationsLookup modifications;

    @GetMapping("/stats") public CatalogStatsDto stats() { return stats.fetchStats(); }
    @GetMapping("/mods/{id}") public ModificationDto modification(@PathVariable long id) { return modification.fetchModification(id); }
    @GetMapping("/mods") public List<ModificationDto> modifications(@RequestParam long gameId) { return modifications.fetchModifications(gameId); }
}
