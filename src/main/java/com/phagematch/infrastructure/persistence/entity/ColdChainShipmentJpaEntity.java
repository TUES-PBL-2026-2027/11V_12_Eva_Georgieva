package com.phagematch.infrastructure.persistence.entity;

import com.phagematch.domain.enums.ShipmentStatus;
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
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "cold_chain_shipments",
    indexes = {
        @Index(name = "idx_shipments_cocktail_proposal", columnList = "cocktail_proposal_id"),
        @Index(name = "idx_shipments_status_hospital", columnList = "status, hospital_id")
    }
)
public class ColdChainShipmentJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "cocktail_proposal_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_shipments_cocktail_proposal")
    )
    private CocktailProposalJpaEntity cocktailProposal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "biobank_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_shipments_biobank")
    )
    private BiobankJpaEntity biobank;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "hospital_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_shipments_hospital")
    )
    private HospitalJpaEntity hospital;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ShipmentStatus status;

    @Column(name = "max_allowed_temp_celsius", nullable = false)
    private double maxAllowedTempCelsius;

    protected ColdChainShipmentJpaEntity() {
    }

    public ColdChainShipmentJpaEntity(
        UUID id,
        Instant createdAtUtc,
        CocktailProposalJpaEntity cocktailProposal,
        BiobankJpaEntity biobank,
        HospitalJpaEntity hospital,
        ShipmentStatus status,
        double maxAllowedTempCelsius
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.cocktailProposal = cocktailProposal;
        this.biobank = biobank;
        this.hospital = hospital;
        this.status = status;
        this.maxAllowedTempCelsius = maxAllowedTempCelsius;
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

    public BiobankJpaEntity getBiobank() {
        return biobank;
    }

    public HospitalJpaEntity getHospital() {
        return hospital;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public double getMaxAllowedTempCelsius() {
        return maxAllowedTempCelsius;
    }
}
