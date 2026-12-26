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
    name = "biobanks",
    uniqueConstraints = @UniqueConstraint(name = "uk_biobanks_name", columnNames = "name")
)
public class BiobankJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Column(name = "api_contact_email", nullable = false, length = 256)
    private String apiContactEmail;

    protected BiobankJpaEntity() {
    }

    public BiobankJpaEntity(UUID id, Instant createdAtUtc, String name, String country, String apiContactEmail) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.name = name;
        this.country = country;
        this.apiContactEmail = apiContactEmail;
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

    public String getCountry() {
        return country;
    }

    public String getApiContactEmail() {
        return apiContactEmail;
    }
}
