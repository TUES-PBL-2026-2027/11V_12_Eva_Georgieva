package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;

public abstract class BasePhageValidationHandler implements PhageValidationHandler {

    private PhageValidationHandler next;

    @Override
    public PhageValidationHandler setNext(PhageValidationHandler next) {
        this.next = next;
        return next;
    }

    @Override
    public ValidationResult validate(PhageStrain phage, BacterialIsolate isolate) {
        ValidationResult result = check(phage, isolate);
        if (!result.isValid()) {
            return result;
        }

        return next != null ? next.validate(phage, isolate) : ValidationResult.valid();
    }

    protected abstract ValidationResult check(PhageStrain phage, BacterialIsolate isolate);
}
