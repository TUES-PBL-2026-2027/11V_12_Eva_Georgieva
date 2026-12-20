package com.phagematch.domain.common;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredOnUtc();
}
