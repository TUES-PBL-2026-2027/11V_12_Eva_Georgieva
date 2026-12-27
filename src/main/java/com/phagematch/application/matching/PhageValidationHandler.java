package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;

public interface PhageValidationHandler {

    PhageValidationHandler setNext(PhageValidationHandler next);

    ValidationResult validate(PhageStrain phage, BacterialIsolate isolate);
}
