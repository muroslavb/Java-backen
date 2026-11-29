package com.example.demo.service;

import com.example.common.dto.CatalogStatsDto;
import com.example.demo.repository.GameRepository;
import com.example.demo.repository.ModificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CatalogStatsServiceTest {

    @Mock
    private ModificationRepository modificationRepository;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private CatalogStatsService statsService;

    @Test
    void getStats_returnsCountsFromRepositories() {
        when(modificationRepository.count()).thenReturn(7L);
        when(gameRepository.count()).thenReturn(3L);

        CatalogStatsDto stats = statsService.getStats();

        assertEquals(7L, stats.totalMods());
        assertEquals(3L, stats.totalGames());
    }
}
