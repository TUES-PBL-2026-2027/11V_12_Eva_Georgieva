package com.phagematch.api.dto;

import java.time.Instant;
import java.util.UUID;

public record BiobankResponse(
    UUID id,
    String name,
    String country,
    String apiContactEmail,
    Instant createdAtUtc
) {
}
