package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;

import java.time.Instant;
import java.util.UUID;

public class CocktailComponent extends BaseEntity {

    public static final double MIN_MATCH_SCORE = 0.0;
    public static final double MAX_MATCH_SCORE = 100.0;

    private final UUID cocktailProposalId;
    private final UUID phageStrainId;
    private final int vialsCount;
    private final double matchScore;

    public CocktailComponent(
        UUID cocktailProposalId,
        UUID phageStrainId,
        int vialsCount,
        double matchScore
    ) {
        if (vialsCount <= 0) {
            throw new IllegalArgumentException("vialsCount must be greater than zero.");
        }
        if (Double.isNaN(matchScore) || matchScore < MIN_MATCH_SCORE || matchScore > MAX_MATCH_SCORE) {
            throw new IllegalArgumentException(
                "matchScore must be between " + MIN_MATCH_SCORE + " and " + MAX_MATCH_SCORE + "."
            );
        }

        this.cocktailProposalId = Guard.requireNonNullUuid(cocktailProposalId, "cocktailProposalId");
        this.phageStrainId = Guard.requireNonNullUuid(phageStrainId, "phageStrainId");
        this.vialsCount = vialsCount;
        this.matchScore = matchScore;
    }

    private CocktailComponent(
        UUID id,
        Instant createdAtUtc,
        UUID cocktailProposalId,
        UUID phageStrainId,
        int vialsCount,
        double matchScore
    ) {
        super(id, createdAtUtc);
        this.cocktailProposalId = cocktailProposalId;
        this.phageStrainId = phageStrainId;
        this.vialsCount = vialsCount;
        this.matchScore = matchScore;
    }

    public static CocktailComponent reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID cocktailProposalId,
        UUID phageStrainId,
        int vialsCount,
        double matchScore
    ) {
        return new CocktailComponent(id, createdAtUtc, cocktailProposalId, phageStrainId, vialsCount, matchScore);
    }

    public UUID getCocktailProposalId() {
        return cocktailProposalId;
    }

    public UUID getPhageStrainId() {
        return phageStrainId;
    }

    public int getVialsCount() {
        return vialsCount;
    }

    public double getMatchScore() {
        return matchScore;
    }
}
