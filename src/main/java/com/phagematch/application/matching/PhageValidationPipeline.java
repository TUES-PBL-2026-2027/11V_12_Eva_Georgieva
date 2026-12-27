package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class PhageValidationPipeline {

    private final PhageValidationHandler head;

    public PhageValidationPipeline() {
        PhageValidationHandler lyticHandler = new LyticLifecycleHandler();
        lyticHandler
            .setNext(new SafetyToxinCheckHandler())
            .setNext(new StockAndExpiryHandler());
        this.head = lyticHandler;
    }

    public ValidationResult validate(PhageStrain phage, BacterialIsolate isolate) {
        Objects.requireNonNull(phage, "phage must not be null.");
        Objects.requireNonNull(isolate, "isolate must not be null.");
        return head.validate(phage, isolate);
    }
}
