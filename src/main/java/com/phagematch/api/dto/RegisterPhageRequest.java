package com.phagematch.api.dto;

import com.phagematch.domain.enums.PhageLifecycleType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;
import java.util.UUID;

public record RegisterPhageRequest(
    @NotNull UUID biobankId,
    @NotBlank String strainCode,
    @NotBlank String targetSpecies,
    @NotNull PhageLifecycleType lifecycleType,
    boolean hasToxinGenes,
    @PositiveOrZero int availableVials,
    @NotNull @Future Instant expirationDateUtc,
    @NotBlank String fastaSequence
) {
}
