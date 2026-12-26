package com.phagematch.infrastructure.persistence.entity;

import com.phagematch.domain.enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "users",
    uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email")
)
public class UserJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @Column(name = "email", nullable = false, length = 256)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 512)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 32)
    private UserRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id", foreignKey = @ForeignKey(name = "fk_users_hospital"))
    private HospitalJpaEntity hospital;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "biobank_id", foreignKey = @ForeignKey(name = "fk_users_biobank"))
    private BiobankJpaEntity biobank;

    protected UserJpaEntity() {
    }

    public UserJpaEntity(
        UUID id,
        Instant createdAtUtc,
        String email,
        String passwordHash,
        UserRole role,
        HospitalJpaEntity hospital,
        BiobankJpaEntity biobank
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.hospital = hospital;
        this.biobank = biobank;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public HospitalJpaEntity getHospital() {
        return hospital;
    }

    public BiobankJpaEntity getBiobank() {
        return biobank;
    }
}
