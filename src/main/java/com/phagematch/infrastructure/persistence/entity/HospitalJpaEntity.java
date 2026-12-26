package com.phagematch.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "hospitals",
    uniqueConstraints = @UniqueConstraint(name = "uk_hospitals_license_code", columnNames = "license_code")
)
public class HospitalJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "license_code", nullable = false, length = 64)
    private String licenseCode;

    protected HospitalJpaEntity() {
    }

    public HospitalJpaEntity(UUID id, Instant createdAtUtc, String name, String city, String licenseCode) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.name = name;
        this.city = city;
        this.licenseCode = licenseCode;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getLicenseCode() {
        return licenseCode;
    }
}
