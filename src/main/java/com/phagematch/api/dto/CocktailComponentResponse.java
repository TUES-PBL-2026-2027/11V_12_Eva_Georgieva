package com.phagematch.api.dto;

import java.util.UUID;

public record CocktailComponentResponse(
    UUID phageStrainId,
    String strainCode,
    int vialsCount,
    double matchScore
) {
}
