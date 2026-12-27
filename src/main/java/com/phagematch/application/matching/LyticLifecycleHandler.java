package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.enums.PhageLifecycleType;

public class LyticLifecycleHandler extends BasePhageValidationHandler {

    @Override
    protected ValidationResult check(PhageStrain phage, BacterialIsolate isolate) {
        if (phage.getLifecycleType() != PhageLifecycleType.LYTIC) {
            return ValidationResult.invalid(
                "Phage strain '" + phage.getStrainCode() + "' is not strictly lytic."
            );
        }
        return ValidationResult.valid();
    }
}
