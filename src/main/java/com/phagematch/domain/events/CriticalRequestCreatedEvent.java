package com.phagematch.domain.events;

import com.phagematch.domain.common.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record CriticalRequestCreatedEvent(
    UUID requestId,
    UUID hospitalId,
    String targetBacterium,
    Instant occurredOnUtc
) implements DomainEvent {
}
