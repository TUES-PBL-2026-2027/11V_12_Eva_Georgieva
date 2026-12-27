package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

final class CocktailMatchingSupport {

    static final int MAX_COCKTAIL_COMPONENTS = 3;
    static final int DEFAULT_VIALS_PER_COMPONENT = 1;

    private static final double EXACT_SPECIES_BASE_SCORE = 80.0;
    private static final double GENUS_MATCH_BASE_SCORE = 55.0;
    private static final double MAX_VIAL_BONUS = 10.0;
    private static final double MAX_SHELF_LIFE_BONUS = 10.0;
    private static final double SHELF_LIFE_DAYS_DIVISOR = 18.0;

    private CocktailMatchingSupport() {
    }

    static CocktailProposal buildProposal(
        String strategyName,
        PhageValidationPipeline validationPipeline,
        TherapyRequest request,
        BacterialIsolate isolate,
        List<PhageStrain> candidates,
        Predicate<PhageStrain> hostRangeFilter
    ) {
        Objects.requireNonNull(request, "request must not be null.");
        Objects.requireNonNull(isolate, "isolate must not be null.");
        Objects.requireNonNull(candidates, "candidates must not be null.");

        Instant now = Instant.now();
        List<ScoredPhage> selected = candidates.stream()
            .filter(phage -> validationPipeline.validate(phage, isolate).isValid())
            .filter(hostRangeFilter)
            .map(phage -> new ScoredPhage(phage, calculateScore(phage, isolate, now)))
            .sorted(
                Comparator.comparingDouble(ScoredPhage::score).reversed()
                    .thenComparing(Comparator.comparingInt((ScoredPhage s) -> s.phage().getAvailableVials()).reversed())
                    .thenComparing(s -> s.phage().getStrainCode())
            )
            .limit(MAX_COCKTAIL_COMPONENTS)
            .toList();

        CocktailProposal proposal = new CocktailProposal(request.getId(), strategyName);
        for (ScoredPhage candidate : selected) {
            proposal.addComponent(
                candidate.phage().getId(),
                DEFAULT_VIALS_PER_COMPONENT,
                candidate.score()
            );
        }

        return proposal;
    }

    static boolean isExactSpeciesMatch(PhageStrain phage, BacterialIsolate isolate) {
        return phage.getTargetSpecies().trim().equalsIgnoreCase(isolate.getSpeciesName().trim());
    }

    static boolean isGenusMatch(PhageStrain phage, BacterialIsolate isolate) {
        return extractGenus(phage.getTargetSpecies()).equals(extractGenus(isolate.getSpeciesName()));
    }

    private static String extractGenus(String speciesName) {
        String trimmed = speciesName.trim().toLowerCase(Locale.ROOT);
        int spaceIndex = trimmed.indexOf(' ');
        return spaceIndex > 0 ? trimmed.substring(0, spaceIndex) : trimmed;
    }

    private static double calculateScore(PhageStrain phage, BacterialIsolate isolate, Instant now) {
        double baseScore = isExactSpeciesMatch(phage, isolate)
            ? EXACT_SPECIES_BASE_SCORE
            : GENUS_MATCH_BASE_SCORE;

        double vialBonus = Math.min(MAX_VIAL_BONUS, phage.getAvailableVials());
        long daysRemaining = Math.max(0L, Duration.between(now, phage.getExpirationDateUtc()).toDays());
        double shelfLifeBonus = Math.min(MAX_SHELF_LIFE_BONUS, daysRemaining / SHELF_LIFE_DAYS_DIVISOR);

        return Math.round((baseScore + vialBonus + shelfLifeBonus) * 100.0) / 100.0;
    }

    private record ScoredPhage(PhageStrain phage, double score) {
    }
}
