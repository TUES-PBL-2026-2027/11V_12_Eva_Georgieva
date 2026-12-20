package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;

import java.time.Instant;
import java.util.UUID;

public class Hospital extends BaseEntity {

    private String name;
    private String city;
    private String licenseCode;

    public Hospital(String name, String city, String licenseCode) {
        this.name = Guard.requireNonBlank(name, "name");
        this.city = Guard.requireNonBlank(city, "city");
        this.licenseCode = Guard.requireNonBlank(licenseCode, "licenseCode");
    }

    private Hospital(UUID id, Instant createdAtUtc, String name, String city, String licenseCode) {
        super(id, createdAtUtc);
        this.name = name;
        this.city = city;
        this.licenseCode = licenseCode;
    }

    public static Hospital reconstitute(
        UUID id,
        Instant createdAtUtc,
        String name,
        String city,
        String licenseCode
    ) {
        return new Hospital(id, createdAtUtc, name, city, licenseCode);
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

    public void updateDetails(String name, String city) {
        this.name = Guard.requireNonBlank(name, "name");
        this.city = Guard.requireNonBlank(city, "city");
    }

    public void updateLicenseCode(String licenseCode) {
        this.licenseCode = Guard.requireNonBlank(licenseCode, "licenseCode");
    }
}
