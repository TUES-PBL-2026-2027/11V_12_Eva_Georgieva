package com.phagematch.api.dto;

import java.time.Instant;
import java.util.UUID;

public record HospitalResponse(
    UUID id,
    String name,
    String city,
    String licenseCode,
    Instant createdAtUtc
) {
}
