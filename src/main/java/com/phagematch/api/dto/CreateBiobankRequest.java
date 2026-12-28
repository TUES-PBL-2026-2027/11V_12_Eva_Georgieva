package com.phagematch.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateBiobankRequest(
    @NotBlank String name,
    @NotBlank String country,
    @NotBlank @Email String apiContactEmail
) {
}
