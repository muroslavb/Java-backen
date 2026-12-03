package com.example.scheduler.client;

import com.example.common.dto.ModificationDto;
import java.util.List;

public interface ModificationsLookup {
    List<ModificationDto> fetchModifications(long gameId);
}
