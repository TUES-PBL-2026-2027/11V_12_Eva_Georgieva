package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;
import com.phagematch.domain.enums.ShipmentStatus;
import com.phagematch.domain.events.ColdChainBreachEvent;

import java.time.Instant;
import java.util.UUID;

public class ColdChainShipment extends BaseEntity {

    public static final double DEFAULT_MAX_COLD_CHAIN_TEMP = 8.0;

    private final UUID cocktailProposalId;
    private final UUID biobankId;
    private final UUID hospitalId;
    private ShipmentStatus status;
    private final double maxAllowedTempCelsius;

    public ColdChainShipment(
        UUID cocktailProposalId,
        UUID biobankId,
        UUID hospitalId,
        double maxAllowedTempCelsius
    ) {
        if (Double.isNaN(maxAllowedTempCelsius) || Double.isInfinite(maxAllowedTempCelsius)) {
            throw new IllegalArgumentException("maxAllowedTempCelsius must be a finite number.");
        }

        this.cocktailProposalId = Guard.requireNonNullUuid(cocktailProposalId, "cocktailProposalId");
        this.biobankId = Guard.requireNonNullUuid(biobankId, "biobankId");
        this.hospitalId = Guard.requireNonNullUuid(hospitalId, "hospitalId");
        this.maxAllowedTempCelsius = maxAllowedTempCelsius;
        this.status = ShipmentStatus.PREPARING;
    }

    public ColdChainShipment(UUID cocktailProposalId, UUID biobankId, UUID hospitalId) {
        this(cocktailProposalId, biobankId, hospitalId, DEFAULT_MAX_COLD_CHAIN_TEMP);
    }

    private ColdChainShipment(
        UUID id,
        Instant createdAtUtc,
        UUID cocktailProposalId,
        UUID biobankId,
        UUID hospitalId,
        ShipmentStatus status,
        double maxAllowedTempCelsius
    ) {
        super(id, createdAtUtc);
        this.cocktailProposalId = cocktailProposalId;
        this.biobankId = biobankId;
        this.hospitalId = hospitalId;
        this.status = status;
        this.maxAllowedTempCelsius = maxAllowedTempCelsius;
    }

    public static ColdChainShipment reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID cocktailProposalId,
        UUID biobankId,
        UUID hospitalId,
        ShipmentStatus status,
        double maxAllowedTempCelsius
    ) {
        return new ColdChainShipment(
            id,
            createdAtUtc,
            cocktailProposalId,
            biobankId,
            hospitalId,
            status,
            maxAllowedTempCelsius
        );
    }

    public UUID getCocktailProposalId() {
        return cocktailProposalId;
    }

    public UUID getBiobankId() {
        return biobankId;
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public double getMaxAllowedTempCelsius() {
        return maxAllowedTempCelsius;
    }

    public void dispatch() {
        if (status != ShipmentStatus.PREPARING) {
            throw new IllegalStateException("Cannot dispatch shipment while status is '" + status + "'.");
        }
        status = ShipmentStatus.IN_TRANSIT;
    }

    public void markDelivered() {
        if (status != ShipmentStatus.IN_TRANSIT) {
            throw new IllegalStateException("Cannot mark shipment as delivered while status is '" + status + "'.");
        }
        status = ShipmentStatus.DELIVERED;
    }

    public void recordTemperature(double tempCelsius) {
        if (Double.isNaN(tempCelsius) || Double.isInfinite(tempCelsius)) {
            throw new IllegalArgumentException("Recorded temperature must be a finite number.");
        }
        if (status == ShipmentStatus.DELIVERED) {
            throw new IllegalStateException("Cannot record temperature after the shipment has been delivered.");
        }

        if (tempCelsius > maxAllowedTempCelsius) {
            status = ShipmentStatus.TEMPERATURE_BREACHED;
            addDomainEvent(new ColdChainBreachEvent(getId(), tempCelsius, Instant.now()));
        }
    }
}
