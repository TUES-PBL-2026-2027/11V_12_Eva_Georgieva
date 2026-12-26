package com.phagematch.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "cocktail_components",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_cocktail_components_proposal_phage",
        columnNames = {"cocktail_proposal_id", "phage_strain_id"}
    )
)
public class CocktailComponentJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "cocktail_proposal_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_cocktail_components_proposal")
    )
    private CocktailProposalJpaEntity cocktailProposal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "phage_strain_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_cocktail_components_phage_strain")
    )
    private PhageStrainJpaEntity phageStrain;

    @Column(name = "vials_count", nullable = false)
    private int vialsCount;

    @Column(name = "match_score", nullable = false)
    private double matchScore;

    protected CocktailComponentJpaEntity() {
    }

    public CocktailComponentJpaEntity(
        UUID id,
        Instant createdAtUtc,
        CocktailProposalJpaEntity cocktailProposal,
        PhageStrainJpaEntity phageStrain,
        int vialsCount,
        double matchScore
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.cocktailProposal = cocktailProposal;
        this.phageStrain = phageStrain;
        this.vialsCount = vialsCount;
        this.matchScore = matchScore;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public CocktailProposalJpaEntity getCocktailProposal() {
        return cocktailProposal;
    }

    public PhageStrainJpaEntity getPhageStrain() {
        return phageStrain;
    }

    public int getVialsCount() {
        return vialsCount;
    }

    public double getMatchScore() {
        return matchScore;
    }
}
