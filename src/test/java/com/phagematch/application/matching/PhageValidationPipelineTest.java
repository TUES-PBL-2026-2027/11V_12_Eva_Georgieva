package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.enums.PhageLifecycleType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhageValidationPipelineTest {

    private final PhageValidationPipeline pipeline = new PhageValidationPipeline();
    private final BacterialIsolate isolate = new BacterialIsolate(
        UUID.randomUUID(),
        "Pseudomonas aeruginosa",
        "MDR-Carbapenem",
        UUID.randomUUID()
    );

    @Test
    void shouldAcceptStrictlyLyticSafeInStockAndUnexpiredPhage() {
        PhageStrain phage = createPhage(
            PhageLifecycleType.LYTIC,
            false,
            10,
            Instant.now().plus(90, ChronoUnit.DAYS)
        );

        ValidationResult result = pipeline.validate(phage, isolate);

        assertTrue(result.isValid());
    }

    @Test
    void shouldRejectTemperatePhage() {
        PhageStrain phage = createPhage(
            PhageLifecycleType.TEMPERATE,
            false,
            10,
            Instant.now().plus(90, ChronoUnit.DAYS)
        );

        ValidationResult result = pipeline.validate(phage, isolate);

        assertFalse(result.isValid());
        assertTrue(result.reason().contains("lytic"));
    }

    @Test
    void shouldRejectPhageWithToxinGenes() {
        PhageStrain phage = createPhage(
            PhageLifecycleType.LYTIC,
            true,
            10,
            Instant.now().plus(90, ChronoUnit.DAYS)
        );

        ValidationResult result = pipeline.validate(phage, isolate);

        assertFalse(result.isValid());
        assertTrue(result.reason().contains("toxin"));
    }

    @Test
    void shouldRejectPhageWithZeroAvailableVials() {
        PhageStrain phage = createPhage(
            PhageLifecycleType.LYTIC,
            false,
            0,
            Instant.now().plus(90, ChronoUnit.DAYS)
        );

        ValidationResult result = pipeline.validate(phage, isolate);

        assertFalse(result.isValid());
        assertTrue(result.reason().contains("vials"));
    }

    @Test
    void shouldRejectExpiredPhage() {
        PhageStrain phage = createPhage(
            PhageLifecycleType.LYTIC,
            false,
            10,
            Instant.now().minus(1, ChronoUnit.DAYS)
        );

        ValidationResult result = pipeline.validate(phage, isolate);

        assertFalse(result.isValid());
        assertTrue(result.reason().contains("expired"));
    }

    private static PhageStrain createPhage(
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc
    ) {
        return new PhageStrain(
            UUID.randomUUID(),
            "PHG-VAL-1",
            "Pseudomonas aeruginosa",
            lifecycleType,
            hasToxinGenes,
            availableVials,
            expirationDateUtc,
            UUID.randomUUID()
        );
    }
}
