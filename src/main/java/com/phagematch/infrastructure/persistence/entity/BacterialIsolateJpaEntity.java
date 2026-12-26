package com.phagematch.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "bacterial_isolates",
    indexes = @Index(name = "idx_isolates_hospital_species", columnList = "hospital_id, species_name")
)
public class BacterialIsolateJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "hospital_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_isolates_hospital")
    )
    private HospitalJpaEntity hospital;

    @Column(name = "species_name", nullable = false, length = 200)
    private String speciesName;

    @Column(name = "resistance_profile", nullable = false, length = 500)
    private String resistanceProfile;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "genomic_sequence_id",
        nullable = false,
        unique = true,
        foreignKey = @ForeignKey(name = "fk_isolates_genomic_sequence")
    )
    private GenomicSequenceJpaEntity genomicSequence;

    protected BacterialIsolateJpaEntity() {
    }

    public BacterialIsolateJpaEntity(
        UUID id,
        Instant createdAtUtc,
        HospitalJpaEntity hospital,
        String speciesName,
        String resistanceProfile,
        GenomicSequenceJpaEntity genomicSequence
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.hospital = hospital;
        this.speciesName = speciesName;
        this.resistanceProfile = resistanceProfile;
        this.genomicSequence = genomicSequence;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public HospitalJpaEntity getHospital() {
        return hospital;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public String getResistanceProfile() {
        return resistanceProfile;
    }

    public GenomicSequenceJpaEntity getGenomicSequence() {
        return genomicSequence;
    }
}
