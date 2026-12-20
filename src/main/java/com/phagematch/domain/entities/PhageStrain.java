package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;
import com.phagematch.domain.enums.PhageLifecycleType;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class PhageStrain extends BaseEntity {

    private final UUID biobankId;
    private final String strainCode;
    private final String targetSpecies;
    private final PhageLifecycleType lifecycleType;
    private final boolean hasToxinGenes;
    private int availableVials;
    private final Instant expirationDateUtc;
    private final UUID genomicSequenceId;
    private long version;

    public PhageStrain(
        UUID biobankId,
        String strainCode,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc,
        UUID genomicSequenceId
    ) {
        if (availableVials < 0) {
            throw new IllegalArgumentException("availableVials cannot be negative.");
        }

        this.biobankId = Guard.requireNonNullUuid(biobankId, "biobankId");
        this.strainCode = Guard.requireNonBlank(strainCode, "strainCode");
        this.targetSpecies = Guard.requireNonBlank(targetSpecies, "targetSpecies");
        this.lifecycleType = Objects.requireNonNull(lifecycleType, "lifecycleType must not be null.");
        this.hasToxinGenes = hasToxinGenes;
        this.availableVials = availableVials;
        this.expirationDateUtc = Objects.requireNonNull(expirationDateUtc, "expirationDateUtc must not be null.");
        this.genomicSequenceId = Guard.requireNonNullUuid(genomicSequenceId, "genomicSequenceId");
        this.version = 0L;
    }

    private PhageStrain(
        UUID id,
        Instant createdAtUtc,
        UUID biobankId,
        String strainCode,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc,
        UUID genomicSequenceId,
        long version
    ) {
        super(id, createdAtUtc);
        this.biobankId = biobankId;
        this.strainCode = strainCode;
        this.targetSpecies = targetSpecies;
        this.lifecycleType = lifecycleType;
        this.hasToxinGenes = hasToxinGenes;
        this.availableVials = availableVials;
        this.expirationDateUtc = expirationDateUtc;
        this.genomicSequenceId = genomicSequenceId;
        this.version = version;
    }

    public static PhageStrain reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID biobankId,
        String strainCode,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc,
        UUID genomicSequenceId,
        long version
    ) {
        return new PhageStrain(
            id,
            createdAtUtc,
            biobankId,
            strainCode,
            targetSpecies,
            lifecycleType,
            hasToxinGenes,
            availableVials,
            expirationDateUtc,
            genomicSequenceId,
            version
        );
    }

    public UUID getBiobankId() {
        return biobankId;
    }

    public String getStrainCode() {
        return strainCode;
    }

    public String getTargetSpecies() {
        return targetSpecies;
    }

    public PhageLifecycleType getLifecycleType() {
        return lifecycleType;
    }

    public boolean isHasToxinGenes() {
        return hasToxinGenes;
    }

    public int getAvailableVials() {
        return availableVials;
    }

    public Instant getExpirationDateUtc() {
        return expirationDateUtc;
    }

    public UUID getGenomicSequenceId() {
        return genomicSequenceId;
    }

    public long getVersion() {
        return version;
    }

    public void reserveVials(int count) {
        if (count <= 0) {
            throw new IllegalStateException("Vial reservation count must be greater than zero.");
        }
        if (lifecycleType != PhageLifecycleType.LYTIC) {
            throw new IllegalStateException("Only strictly lytic phages can be reserved for therapy.");
        }
        if (!expirationDateUtc.isAfter(Instant.now())) {
            throw new IllegalStateException("Cannot reserve vials from an expired phage strain.");
        }
        if (availableVials < count) {
            throw new IllegalStateException(
                "Insufficient vials available for strain '" + strainCode
                    + "'. Requested: " + count + ", available: " + availableVials + "."
            );
        }

        availableVials -= count;
    }

    public void restockVials(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Restock count must be greater than zero.");
        }
        availableVials += count;
    }
}
