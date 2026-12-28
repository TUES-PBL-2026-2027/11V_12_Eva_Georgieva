package com.phagematch.infrastructure.persistence.entity;

import com.phagematch.domain.enums.PhageLifecycleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "phage_strains",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_phage_strains_biobank_code",
        columnNames = {"biobank_id", "strain_code"}
    ),
    indexes = @Index(
        name = "idx_phage_strains_species_lifecycle",
        columnList = "target_species, lifecycle_type"
    )
)
public class PhageStrainJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "biobank_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_phage_strains_biobank")
    )
    private BiobankJpaEntity biobank;

    @Column(name = "strain_code", nullable = false, length = 64)
    private String strainCode;

    @Column(name = "target_species", nullable = false, length = 200)
    private String targetSpecies;

    @Enumerated(EnumType.STRING)
    @Column(name = "lifecycle_type", nullable = false, length = 32)
    private PhageLifecycleType lifecycleType;

    @Column(name = "has_toxin_genes", nullable = false)
    private boolean hasToxinGenes;

    @Column(name = "available_vials", nullable = false)
    private int availableVials;

    @Column(name = "expiration_date_utc", nullable = false)
    private Instant expirationDateUtc;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "genomic_sequence_id",
        nullable = false,
        unique = true,
        foreignKey = @ForeignKey(name = "fk_phage_strains_genomic_sequence")
    )
    private GenomicSequenceJpaEntity genomicSequence;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected PhageStrainJpaEntity() {
    }

    /**
     * Constructor for brand-new rows: leaves {@code version} null so Spring Data treats the
     * entity as new (persist instead of merge); Hibernate initialises the version to 0 on insert.
     */
    public PhageStrainJpaEntity(
        UUID id,
        Instant createdAtUtc,
        BiobankJpaEntity biobank,
        String strainCode,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc,
        GenomicSequenceJpaEntity genomicSequence
    ) {
        this(id, createdAtUtc, biobank, strainCode, targetSpecies, lifecycleType,
            hasToxinGenes, availableVials, expirationDateUtc, genomicSequence, null);
    }

    public PhageStrainJpaEntity(
        UUID id,
        Instant createdAtUtc,
        BiobankJpaEntity biobank,
        String strainCode,
        String targetSpecies,
        PhageLifecycleType lifecycleType,
        boolean hasToxinGenes,
        int availableVials,
        Instant expirationDateUtc,
        GenomicSequenceJpaEntity genomicSequence,
        Long version
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.biobank = biobank;
        this.strainCode = strainCode;
        this.targetSpecies = targetSpecies;
        this.lifecycleType = lifecycleType;
        this.hasToxinGenes = hasToxinGenes;
        this.availableVials = availableVials;
        this.expirationDateUtc = expirationDateUtc;
        this.genomicSequence = genomicSequence;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public BiobankJpaEntity getBiobank() {
        return biobank;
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

    public GenomicSequenceJpaEntity getGenomicSequence() {
        return genomicSequence;
    }

    public Long getVersion() {
        return version;
    }

    public void setAvailableVials(int availableVials) {
        this.availableVials = availableVials;
    }
}
