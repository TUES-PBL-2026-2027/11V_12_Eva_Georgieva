package com.phagematch.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SubmitTherapyRequest(
    @NotNull UUID hospitalId,
    @NotBlank String patientExternalId,
    @NotBlank String speciesName,
    @NotBlank String resistanceProfile,
    @NotBlank String fastaSequence,
    boolean critical,
    String strategyName
) {
}
