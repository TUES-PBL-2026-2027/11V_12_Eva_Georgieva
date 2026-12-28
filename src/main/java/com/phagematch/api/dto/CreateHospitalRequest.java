package com.phagematch.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateHospitalRequest(
    @NotBlank String name,
    @NotBlank String city,
    @NotBlank String licenseCode
) {
}
