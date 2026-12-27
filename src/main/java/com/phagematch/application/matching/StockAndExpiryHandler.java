package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;

import java.time.Instant;

public class StockAndExpiryHandler extends BasePhageValidationHandler {

    @Override
    protected ValidationResult check(PhageStrain phage, BacterialIsolate isolate) {
        if (phage.getAvailableVials() <= 0) {
            return ValidationResult.invalid(
                "Phage strain '" + phage.getStrainCode() + "' has no available vials."
            );
        }
        if (!phage.getExpirationDateUtc().isAfter(Instant.now())) {
            return ValidationResult.invalid(
                "Phage strain '" + phage.getStrainCode() + "' is expired."
            );
        }
        return ValidationResult.valid();
    }
}
