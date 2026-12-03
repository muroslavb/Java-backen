package com.example.demo.controller;

import com.example.common.dto.CatalogStatsDto;
import com.example.common.dto.ModificationDto;
import com.example.demo.repository.ModificationRepository;
import com.example.demo.service.CatalogStatsService;
import com.example.demo.mapper.ModificationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/internal/catalog")
@RequiredArgsConstructor
public class InternalCatalogController {
    private final CatalogStatsService stats;
    private final ModificationRepository modifications;
    private final ModificationMapper mapper;

    @GetMapping("/stats") public CatalogStatsDto stats() { return stats.getStats(); }
    @GetMapping("/mods/{id}") public ModificationDto modification(@PathVariable Long id) {
        return modifications.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Modification not found"));
    }
    @GetMapping("/mods") public List<ModificationDto> modifications(@RequestParam Long gameId) {
        return modifications.findAllByGame_Id(gameId).stream().map(mapper::toDto).toList();
    }
}
