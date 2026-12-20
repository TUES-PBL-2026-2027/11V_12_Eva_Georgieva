package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;
import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.domain.events.CriticalRequestCreatedEvent;

import java.time.Instant;
import java.util.UUID;

public class TherapyRequest extends BaseEntity {

    private final UUID hospitalId;
    private final UUID isolateId;
    private final String patientExternalId;
    private final String targetBacterium;
    private final boolean critical;
    private RequestStatus status;

    public TherapyRequest(
        UUID hospitalId,
        UUID isolateId,
        String patientExternalId,
        String targetBacterium,
        boolean critical
    ) {
        this.hospitalId = Guard.requireNonNullUuid(hospitalId, "hospitalId");
        this.isolateId = Guard.requireNonNullUuid(isolateId, "isolateId");
        this.patientExternalId = Guard.requireNonBlank(patientExternalId, "patientExternalId");
        this.targetBacterium = Guard.requireNonBlank(targetBacterium, "targetBacterium");
        this.critical = critical;
        this.status = RequestStatus.PENDING;

        if (this.critical) {
            addDomainEvent(new CriticalRequestCreatedEvent(
                getId(),
                this.hospitalId,
                this.targetBacterium,
                getCreatedAtUtc()
            ));
        }
    }

    private TherapyRequest(
        UUID id,
        Instant createdAtUtc,
        UUID hospitalId,
        UUID isolateId,
        String patientExternalId,
        String targetBacterium,
        boolean critical,
        RequestStatus status
    ) {
        super(id, createdAtUtc);
        this.hospitalId = hospitalId;
        this.isolateId = isolateId;
        this.patientExternalId = patientExternalId;
        this.targetBacterium = targetBacterium;
        this.critical = critical;
        this.status = status;
    }

    public static TherapyRequest reconstitute(
        UUID id,
        Instant createdAtUtc,
        UUID hospitalId,
        UUID isolateId,
        String patientExternalId,
        String targetBacterium,
        boolean critical,
        RequestStatus status
    ) {
        return new TherapyRequest(
            id,
            createdAtUtc,
            hospitalId,
            isolateId,
            patientExternalId,
            targetBacterium,
            critical,
            status
        );
    }

    public UUID getHospitalId() {
        return hospitalId;
    }

    public UUID getIsolateId() {
        return isolateId;
    }

    public String getPatientExternalId() {
        return patientExternalId;
    }

    public String getTargetBacterium() {
        return targetBacterium;
    }

    public boolean isCritical() {
        return critical;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void markAnalyzing() {
        ensureStatus(RequestStatus.PENDING, "start analyzing");
        status = RequestStatus.ANALYZING;
    }

    public void markProposalReady() {
        ensureStatus(RequestStatus.ANALYZING, "mark proposal ready for");
        status = RequestStatus.PROPOSAL_READY;
    }

    public void approve() {
        ensureStatus(RequestStatus.PROPOSAL_READY, "approve");
        status = RequestStatus.APPROVED;
    }

    public void markDispatched() {
        ensureStatus(RequestStatus.APPROVED, "dispatch");
        status = RequestStatus.DISPATCHED;
    }

    public void reject() {
        if (status == RequestStatus.APPROVED
            || status == RequestStatus.DISPATCHED
            || status == RequestStatus.REJECTED) {
            throw new IllegalStateException("Cannot reject therapy request while status is '" + status + "'.");
        }
        status = RequestStatus.REJECTED;
    }

    private void ensureStatus(RequestStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException(
                "Cannot " + action + " therapy request while status is '" + status
                    + "'. Expected '" + expected + "'."
            );
        }
    }
}
