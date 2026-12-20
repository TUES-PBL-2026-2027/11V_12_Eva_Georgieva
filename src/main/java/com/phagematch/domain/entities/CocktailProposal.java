package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CocktailProposal extends BaseEntity {

    private final UUID therapyRequestId;
    private final String strategyUsed;
    private final Instant generatedAtUtc;
    private boolean approved;
    private final List<CocktailComponent> components = new ArrayList<>();

    public CocktailProposal(UUID therapyRequestId, String strategyUsed) {
        this.therapyRequestId = Guard.requireNonNullUuid(therapyRequestId, "therapyRequestId");
        this.strategyUsed = Guard.requireNonBlank(strategyUsed, "strategyUsed");
        this.generatedAtUtc = Instant.now();
        this.approved = false;
    }

    private CocktailProposal(
        UUID id,
        Instant createdAtUtc,
        UUID therapyRequestId,
        String strategyUsed,
        Instant generatedAtUtc,
        boolean approved,
        List<CocktailComponent> components
    ) {
        super(id, createdAtUtc);
        this.therapyRequestId = therapyRequestId;
        this.strategyUsed = strategyUsed;
        this.generatedAtUtc = generatedAtUtc;
        this.approved = approved;
        this.components.addAll(components);
    }

    public static CocktailProposal reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID therapyRequestId,
        String strategyUsed,
        Instant generatedAtUtc,
        boolean approved,
        List<CocktailComponent> components
    ) {
        return new CocktailProposal(
            id,
            createdAtUtc,
            therapyRequestId,
            strategyUsed,
            generatedAtUtc,
            approved,
            components
        );
    }

    public UUID getTherapyRequestId() {
        return therapyRequestId;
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

    public List<CocktailComponent> getComponents() {
        return Collections.unmodifiableList(components);
    }

    public void addComponent(UUID phageStrainId, int vialsCount, double matchScore) {
        if (approved) {
            throw new IllegalStateException("Cannot modify components of an approved cocktail proposal.");
        }
        boolean exists = components.stream().anyMatch(c -> c.getPhageStrainId().equals(phageStrainId));
        if (exists) {
            throw new IllegalStateException("Phage strain '" + phageStrainId + "' is already part of this proposal.");
        }

        components.add(new CocktailComponent(getId(), phageStrainId, vialsCount, matchScore));
    }

    public void approve() {
        if (approved) {
            throw new IllegalStateException("Cocktail proposal is already approved.");
        }
        if (components.isEmpty()) {
            throw new IllegalStateException("Cannot approve an empty cocktail proposal.");
        }
        approved = true;
    }
}
