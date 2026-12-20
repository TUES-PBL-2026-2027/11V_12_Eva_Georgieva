package com.phagematch.domain;

import com.phagematch.domain.entities.ColdChainShipment;
import com.phagematch.domain.enums.ShipmentStatus;
import com.phagematch.domain.events.ColdChainBreachEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ColdChainShipmentTest {

    @Test
    void shouldStayInTransitWhenTemperatureIsWithinLimit() {
        ColdChainShipment shipment = new ColdChainShipment(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID()
        );
        shipment.dispatch();

        shipment.recordTemperature(6.5);

        assertEquals(ShipmentStatus.IN_TRANSIT, shipment.getStatus());
        assertTrue(shipment.getDomainEvents().isEmpty());
    }

    @Test
    void shouldBreachColdChainAndRaiseEventWhenTemperatureExceedsMax() {
        ColdChainShipment shipment = new ColdChainShipment(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID()
        );
        shipment.dispatch();

        shipment.recordTemperature(9.2);

        assertEquals(ShipmentStatus.TEMPERATURE_BREACHED, shipment.getStatus());
        assertEquals(1, shipment.getDomainEvents().size());
        ColdChainBreachEvent event = assertInstanceOf(
            ColdChainBreachEvent.class,
            shipment.getDomainEvents().getFirst()
        );
        assertEquals(9.2, event.recordedTemperatureCelsius());
    }
}
