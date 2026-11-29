package com.example.common.event;

import java.time.Instant;

public record ModCreatedEvent(
        String eventId,
        Long modId,
        Long gameId,
        String modName,
        String version,
        String authorUsername,
        Instant occurredAt) {
}
