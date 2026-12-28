package com.phagematch.api.dto;

import com.phagematch.domain.enums.PhageLifecycleType;

import java.time.Instant;
import java.util.UUID;

public record PhageResponse(
    UUID id,
    UUID biobankId,
    String strainCode,
    String targetSpecies,
    PhageLifecycleType lifecycleType,
    boolean hasToxinGenes,
    int availableVials,
    Instant expirationDateUtc,
    String sha256Checksum,
    Instant createdAtUtc
) {
}
