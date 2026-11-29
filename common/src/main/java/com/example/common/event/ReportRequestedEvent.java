package com.example.common.event;

import java.time.Instant;

public record ReportRequestedEvent(
        String eventId,
        Long modId,
        String modName,
        String requestedBy,
        Instant occurredAt) {
}
