package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;
import com.phagematch.domain.enums.UserRole;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class User extends BaseEntity {

    private final String email;
    private String passwordHash;
    private final UserRole role;
    private final UUID hospitalId;
    private final UUID biobankId;

    public User(
        String email,
        String passwordHash,
        UserRole role,
        UUID hospitalId,
        UUID biobankId
    ) {
        Objects.requireNonNull(role, "role must not be null.");
        validateAffiliation(role, hospitalId, biobankId);

        this.email = Guard.requireValidEmail(email, "email").toLowerCase(Locale.ROOT);
        this.passwordHash = Guard.requireNonBlank(passwordHash, "passwordHash");
        this.role = role;
        this.hospitalId = hospitalId;
        this.biobankId = biobankId;
    }

    private User(
        UUID id,
        Instant createdAtUtc,
        String email,
        String passwordHash,
        UserRole role,
        UUID hospitalId,
        UUID biobankId
    ) {
        super(id, createdAtUtc);
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.hospitalId = hospitalId;
        this.biobankId = biobankId;
    }

    public static User reconstitute(
        UUID id,
        Instant createdAtUtc,
        String email,
        String passwordHash,
        UserRole role,
        UUID hospitalId,
        UUID biobankId
    ) {
        return new User(id, createdAtUtc, email, passwordHash, role, hospitalId, biobankId);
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

    public UUID getHospitalId() {
        return hospitalId;
    }

    public UUID getBiobankId() {
        return biobankId;
    }

    public void updatePasswordHash(String newPasswordHash) {
        this.passwordHash = Guard.requireNonBlank(newPasswordHash, "newPasswordHash");
    }

    private static void validateAffiliation(UserRole role, UUID hospitalId, UUID biobankId) {
        switch (role) {
            case HOSPITAL_PHYSICIAN -> {
                if (hospitalId == null) {
                    throw new IllegalArgumentException("A hospital physician must belong to a valid hospital.");
                }
                if (biobankId != null) {
                    throw new IllegalArgumentException("A hospital physician cannot be assigned to a biobank.");
                }
            }
            case BIOBANK_CURATOR -> {
                if (biobankId == null) {
                    throw new IllegalArgumentException("A biobank curator must belong to a valid biobank.");
                }
                if (hospitalId != null) {
                    throw new IllegalArgumentException("A biobank curator cannot be assigned to a hospital.");
                }
            }
            case SYSTEM_ADMIN -> {
                if (hospitalId != null && biobankId != null) {
                    throw new IllegalArgumentException("A system admin cannot belong to both a hospital and a biobank.");
                }
            }
        }
    }
}
