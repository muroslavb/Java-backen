package com.example.scheduler.client;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import java.util.List;

@HttpExchange("/internal/catalog")
public interface CatalogHttpApi {
    @GetExchange("/stats") CatalogStatsDto fetchStats();
    @GetExchange("/mods/{id}") ModificationDto fetchModification(@PathVariable long id);
    @GetExchange("/mods") List<ModificationDto> fetchModifications(@RequestParam("gameId") long gameId);
}
