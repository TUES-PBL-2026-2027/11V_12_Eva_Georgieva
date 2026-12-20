package com.phagematch.domain.events;

import com.phagematch.domain.common.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record ColdChainBreachEvent(
    UUID shipmentId,
    double recordedTemperatureCelsius,
    Instant occurredOnUtc
) implements DomainEvent {
}
