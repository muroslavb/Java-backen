package com.example.demo.service;

import com.example.common.dto.CatalogStatsDto;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.ModificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogStatsService {

    private final ModificationRepository modificationRepository;
    private final GameRepository gameRepository;

    public CatalogStatsDto getStats() {
        return new CatalogStatsDto(modificationRepository.count(), gameRepository.count());
    }
}
