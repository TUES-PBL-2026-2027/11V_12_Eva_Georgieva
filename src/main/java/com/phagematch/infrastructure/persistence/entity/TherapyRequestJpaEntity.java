package com.phagematch.infrastructure.persistence.entity;

import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.infrastructure.persistence.converters.EncryptedStringConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
    name = "therapy_requests",
    indexes = {
        @Index(name = "idx_therapy_requests_status", columnList = "status"),
        @Index(name = "idx_therapy_requests_hospital_status", columnList = "hospital_id, status")
    }
)
public class TherapyRequestJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "hospital_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_therapy_requests_hospital")
    )
    private HospitalJpaEntity hospital;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "isolate_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_therapy_requests_isolate")
    )
    private BacterialIsolateJpaEntity isolate;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "patient_external_id", nullable = false, length = 512)
    private String patientExternalId;

    @Column(name = "target_bacterium", nullable = false, length = 200)
    private String targetBacterium;

    @Column(name = "is_critical", nullable = false)
    private boolean critical;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RequestStatus status;

    protected TherapyRequestJpaEntity() {
    }

    public TherapyRequestJpaEntity(
        UUID id,
        Instant createdAtUtc,
        HospitalJpaEntity hospital,
        BacterialIsolateJpaEntity isolate,
        String patientExternalId,
        String targetBacterium,
        boolean critical,
        RequestStatus status
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.hospital = hospital;
        this.isolate = isolate;
        this.patientExternalId = patientExternalId;
        this.targetBacterium = targetBacterium;
        this.critical = critical;
        this.status = status;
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

    public BacterialIsolateJpaEntity getIsolate() {
        return isolate;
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

    public void setStatus(RequestStatus status) {
        this.status = status;
    }
}
