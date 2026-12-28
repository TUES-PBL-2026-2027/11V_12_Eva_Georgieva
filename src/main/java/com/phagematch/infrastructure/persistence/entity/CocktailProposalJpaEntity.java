package com.phagematch.infrastructure.persistence.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "cocktail_proposals",
    indexes = @Index(name = "idx_cocktail_proposals_therapy_request", columnList = "therapy_request_id")
)
public class CocktailProposalJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "therapy_request_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_cocktail_proposals_therapy_request")
    )
    private TherapyRequestJpaEntity therapyRequest;

    @Column(name = "strategy_used", nullable = false, length = 128)
    private String strategyUsed;

    @Column(name = "generated_at_utc", nullable = false)
    private Instant generatedAtUtc;

    @Column(name = "is_approved", nullable = false)
    private boolean approved;

    @OneToMany(mappedBy = "cocktailProposal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CocktailComponentJpaEntity> components = new ArrayList<>();

    protected CocktailProposalJpaEntity() {
    }

    public CocktailProposalJpaEntity(
        UUID id,
        Instant createdAtUtc,
        TherapyRequestJpaEntity therapyRequest,
        String strategyUsed,
        Instant generatedAtUtc,
        boolean approved
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.therapyRequest = therapyRequest;
        this.strategyUsed = strategyUsed;
        this.generatedAtUtc = generatedAtUtc;
        this.approved = approved;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public TherapyRequestJpaEntity getTherapyRequest() {
        return therapyRequest;
    }

    public String getStrategyUsed() {
        return strategyUsed;
    }

    public Instant getGeneratedAtUtc() {
        return generatedAtUtc;
    }

    public boolean isApproved() {
        return approved;
    }

    public List<CocktailComponentJpaEntity> getComponents() {
        return components;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }
}
