package com.phagematch.api.dto;

import com.phagematch.domain.enums.RequestStatus;

import java.time.Instant;
import java.util.UUID;

public record TherapyRequestResponse(
    UUID id,
    UUID hospitalId,
    UUID isolateId,
    String targetBacterium,
    boolean critical,
    RequestStatus status,
    Instant createdAtUtc,
    CocktailProposalResponse proposal
) {
}
