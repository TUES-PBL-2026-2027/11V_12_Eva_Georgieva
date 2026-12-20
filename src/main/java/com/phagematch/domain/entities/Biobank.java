package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;

import java.time.Instant;
import java.util.UUID;

public class Biobank extends BaseEntity {

    private String name;
    private String country;
    private String apiContactEmail;

    public Biobank(String name, String country, String apiContactEmail) {
        this.name = Guard.requireNonBlank(name, "name");
        this.country = Guard.requireNonBlank(country, "country");
        this.apiContactEmail = Guard.requireValidEmail(apiContactEmail, "apiContactEmail");
    }

    private Biobank(
        UUID id,
        Instant createdAtUtc,
        String name,
        String country,
        String apiContactEmail
    ) {
        super(id, createdAtUtc);
        this.name = name;
        this.country = country;
        this.apiContactEmail = apiContactEmail;
    }

    public static Biobank reconstitute(
        UUID id,
        Instant createdAtUtc,
        String name,
        String country,
        String apiContactEmail
    ) {
        return new Biobank(id, createdAtUtc, name, country, apiContactEmail);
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

    public void updateContactEmail(String apiContactEmail) {
        this.apiContactEmail = Guard.requireValidEmail(apiContactEmail, "apiContactEmail");
    }
}
