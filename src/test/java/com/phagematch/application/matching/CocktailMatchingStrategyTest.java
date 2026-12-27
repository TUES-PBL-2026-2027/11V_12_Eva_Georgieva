package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailComponent;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;
import com.phagematch.domain.enums.PhageLifecycleType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CocktailMatchingStrategyTest {

    private final PhageValidationPipeline pipeline = new PhageValidationPipeline();
    private final StrictGenomicMatchStrategy strictStrategy = new StrictGenomicMatchStrategy(pipeline);
    private final BroadHostRangeStrategy broadStrategy = new BroadHostRangeStrategy(pipeline);

    @Test
    void strictStrategyShouldSelectUpToThreeValidExactSpeciesMatchesOrderedByScore() {
        BacterialIsolate isolate = createIsolate("Pseudomonas aeruginosa");
        TherapyRequest request = createRequest(isolate);

        PhageStrain bestExact = createPhage("PHG-BEST", "pseudomonas aeruginosa", PhageLifecycleType.LYTIC, false, 15, 200);
        PhageStrain secondExact = createPhage("PHG-MID", "Pseudomonas aeruginosa", PhageLifecycleType.LYTIC, false, 5, 90);
        PhageStrain thirdExact = createPhage("PHG-LOW", "Pseudomonas aeruginosa", PhageLifecycleType.LYTIC, false, 2, 30);
        PhageStrain fourthExact = createPhage("PHG-FOURTH", "Pseudomonas aeruginosa", PhageLifecycleType.LYTIC, false, 1, 10);
        PhageStrain genusOnly = createPhage("PHG-GENUS", "Pseudomonas putida", PhageLifecycleType.LYTIC, false, 20, 200);
        PhageStrain toxicExact = createPhage("PHG-TOX", "Pseudomonas aeruginosa", PhageLifecycleType.LYTIC, true, 20, 200);
        PhageStrain temperateExact = createPhage("PHG-TEMP", "Pseudomonas aeruginosa", PhageLifecycleType.TEMPERATE, false, 20, 200);

        CocktailProposal proposal = strictStrategy.generateProposal(
            request,
            isolate,
            List.of(fourthExact, genusOnly, toxicExact, bestExact, temperateExact, thirdExact, secondExact)
        );

        assertEquals("STRICT_GENOMIC", strictStrategy.getStrategyName());
        assertEquals("STRICT_GENOMIC", proposal.getStrategyUsed());
        assertEquals(3, proposal.getComponents().size());

        List<UUID> selectedIds = proposal.getComponents().stream()
            .map(CocktailComponent::getPhageStrainId)
            .toList();
        assertEquals(List.of(bestExact.getId(), secondExact.getId(), thirdExact.getId()), selectedIds);
    }

    @Test
    void broadStrategyShouldIncludeGenusMatchesAndPrioritizeExactSpecies() {
        BacterialIsolate isolate = createIsolate("Pseudomonas aeruginosa");
        TherapyRequest request = createRequest(isolate);

        PhageStrain exactMatch = createPhage("PHG-EXACT", "Pseudomonas aeruginosa", PhageLifecycleType.LYTIC, false, 8, 120);
        PhageStrain genusMatch1 = createPhage("PHG-PUTIDA", "Pseudomonas putida", PhageLifecycleType.LYTIC, false, 12, 180);
        PhageStrain genusMatch2 = createPhage("PHG-FLUOR", "Pseudomonas fluorescens", PhageLifecycleType.LYTIC, false, 4, 60);
        PhageStrain unrelatedSpecies = createPhage("PHG-KLEB", "Klebsiella pneumoniae", PhageLifecycleType.LYTIC, false, 20, 200);
        PhageStrain emptyStockGenus = createPhage("PHG-EMPTY", "Pseudomonas stutzeri", PhageLifecycleType.LYTIC, false, 0, 200);

        CocktailProposal proposal = broadStrategy.generateProposal(
            request,
            isolate,
            List.of(unrelatedSpecies, genusMatch2, emptyStockGenus, genusMatch1, exactMatch)
        );

        assertEquals("BROAD_HOST_RANGE", broadStrategy.getStrategyName());
        assertEquals("BROAD_HOST_RANGE", proposal.getStrategyUsed());
        assertEquals(3, proposal.getComponents().size());

        List<UUID> selectedIds = proposal.getComponents().stream()
            .map(CocktailComponent::getPhageStrainId)
            .toList();
        assertEquals(List.of(exactMatch.getId(), genusMatch1.getId(), genusMatch2.getId()), selectedIds);
        assertTrue(
            proposal.getComponents().get(0).getMatchScore() > proposal.getComponents().get(1).getMatchScore()
        );
    }

    private static BacterialIsolate createIsolate(String speciesName) {
        return new BacterialIsolate(
            UUID.randomUUID(),
            speciesName,
            "MDR",
            UUID.randomUUID()
        );
    }

    private static TherapyRequest createRequest(BacterialIsolate isolate) {
        return new TherapyRequest(
            isolate.getHospitalId(),
            isolate.getId(),
            "PAT-555",
            isolate.getSpeciesName(),
            true
        );
    }

    private static PhageStrain createPhage(
        String code,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        long validDays
    ) {
        return new PhageStrain(
            UUID.randomUUID(),
            code,
            targetSpecies,
            lifecycleType,
            hasToxinGenes,
            availableVials,
            Instant.now().plus(validDays, ChronoUnit.DAYS),
            UUID.randomUUID()
        );
    }
}
