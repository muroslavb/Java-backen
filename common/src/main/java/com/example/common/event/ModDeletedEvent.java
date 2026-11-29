package com.example.common.event;

import java.time.Instant;

public record ModDeletedEvent(
        String eventId,
        Long modId,
        Instant occurredAt) {
}
