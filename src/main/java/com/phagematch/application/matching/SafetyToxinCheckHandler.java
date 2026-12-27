package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;

public class SafetyToxinCheckHandler extends BasePhageValidationHandler {

    @Override
    protected ValidationResult check(PhageStrain phage, BacterialIsolate isolate) {
        if (phage.isHasToxinGenes()) {
            return ValidationResult.invalid(
                "Phage strain '" + phage.getStrainCode() + "' carries toxin genes."
            );
        }
        return ValidationResult.valid();
    }
}
