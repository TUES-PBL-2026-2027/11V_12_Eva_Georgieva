package com.phagematch.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CocktailProposalResponse(
    UUID id,
    String strategyUsed,
    Instant generatedAtUtc,
    boolean approved,
    List<CocktailComponentResponse> components
) {
}
