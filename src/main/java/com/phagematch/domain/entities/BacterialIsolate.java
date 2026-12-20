package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;

import java.time.Instant;
import java.util.UUID;

public class BacterialIsolate extends BaseEntity {

    private final UUID hospitalId;
    private final String speciesName;
    private String resistanceProfile;
    private final UUID genomicSequenceId;

    public BacterialIsolate(
        UUID hospitalId,
        String speciesName,
        String resistanceProfile,
        UUID genomicSequenceId
    ) {
        this.hospitalId = Guard.requireNonNullUuid(hospitalId, "hospitalId");
        this.speciesName = Guard.requireNonBlank(speciesName, "speciesName");
        this.resistanceProfile = Guard.requireNonBlank(resistanceProfile, "resistanceProfile");
        this.genomicSequenceId = Guard.requireNonNullUuid(genomicSequenceId, "genomicSequenceId");
    }

    private BacterialIsolate(
        UUID id,
        Instant createdAtUtc,
        UUID hospitalId,
        String speciesName,
        String resistanceProfile,
        UUID genomicSequenceId
    ) {
        super(id, createdAtUtc);
        this.hospitalId = hospitalId;
        this.speciesName = speciesName;
        this.resistanceProfile = resistanceProfile;
        this.genomicSequenceId = genomicSequenceId;
    }

    public static BacterialIsolate reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID hospitalId,
        String speciesName,
        String resistanceProfile,
        UUID genomicSequenceId
    ) {
        return new BacterialIsolate(id, createdAtUtc, hospitalId, speciesName, resistanceProfile, genomicSequenceId);
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public String getResistanceProfile() {
        return resistanceProfile;
    }

    public UUID getGenomicSequenceId() {
        return genomicSequenceId;
    }

    public void updateResistanceProfile(String resistanceProfile) {
        this.resistanceProfile = Guard.requireNonBlank(resistanceProfile, "resistanceProfile");
    }
}
