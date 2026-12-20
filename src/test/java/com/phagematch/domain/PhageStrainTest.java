package com.phagematch.domain;

import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.enums.PhageLifecycleType;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PhageStrainTest {

    @Test
    void shouldReserveVialsWhenStrainIsLyticValidAndInStock() {
        PhageStrain strain = createStrain(PhageLifecycleType.LYTIC, 10, Instant.now().plus(30, ChronoUnit.DAYS));

        strain.reserveVials(4);

        assertEquals(6, strain.getAvailableVials());
    }

    @Test
    void shouldRejectReservationForTemperatePhage() {
        PhageStrain strain = createStrain(PhageLifecycleType.TEMPERATE, 10, Instant.now().plus(30, ChronoUnit.DAYS));

        assertThrows(IllegalStateException.class, () -> strain.reserveVials(2));
    }

    @Test
    void shouldRejectReservationWhenExpired() {
        PhageStrain strain = createStrain(PhageLifecycleType.LYTIC, 10, Instant.now().minus(1, ChronoUnit.DAYS));

        assertThrows(IllegalStateException.class, () -> strain.reserveVials(2));
    }

    @Test
    void shouldRejectReservationWhenInsufficientVialsOrNonPositiveCount() {
        PhageStrain strain = createStrain(PhageLifecycleType.LYTIC, 3, Instant.now().plus(30, ChronoUnit.DAYS));

        assertThrows(IllegalStateException.class, () -> strain.reserveVials(0));
        assertThrows(IllegalStateException.class, () -> strain.reserveVials(4));
    }

    private static PhageStrain createStrain(
        PhageLifecycleType lifecycleType,
        int availableVials,
        Instant expirationDateUtc
    ) {
        return new PhageStrain(
            UUID.randomUUID(),
            "PHG-001",
            "Pseudomonas aeruginosa",
            lifecycleType,
            false,
            availableVials,
            expirationDateUtc,
            UUID.randomUUID()
        );
    }
}
