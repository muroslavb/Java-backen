package com.example.scheduler.client;

import com.example.common.dto.ModificationDto;

public interface ModificationLookup {
    ModificationDto fetchModification(long id);
}
