package com.example.demo.controller;

import com.example.common.dto.CatalogStatsDto;
import com.example.demo.service.CatalogStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final CatalogStatsService statsService;

    @GetMapping
    public CatalogStatsDto getStats() {
        return statsService.getStats();
    }
}
