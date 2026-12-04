package com.ducami.contracts.event;

import java.time.Instant;
import java.util.UUID;

public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int version,
        Instant occurredAt,
        T data
) {

    public static <T extends EventSchema> EventEnvelope<T> of(T event, Instant now) {
        return new EventEnvelope<>(
                UUID.randomUUID(),
                event.eventType(),
                event.version(),
                now,
                event
        );
    }
}
