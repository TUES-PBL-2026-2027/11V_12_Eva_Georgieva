package com.phagematch.domain;

import com.phagematch.domain.entities.TherapyRequest;
import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.domain.events.CriticalRequestCreatedEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TherapyRequestTest {

    @Test
    void shouldRaiseCriticalEventWhenCreatedAsCritical() {
        TherapyRequest request = new TherapyRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "PAT-9001",
            "Klebsiella pneumoniae",
            true
        );

        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals(1, request.getDomainEvents().size());
        assertInstanceOf(CriticalRequestCreatedEvent.class, request.getDomainEvents().getFirst());
    }

    @Test
    void shouldNotRaiseCriticalEventWhenNonCritical() {
        TherapyRequest request = new TherapyRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "PAT-9002",
            "Staphylococcus aureus",
            false
        );

        assertTrue(request.getDomainEvents().isEmpty());
    }

    @Test
    void shouldEnforceValidStatusTransitions() {
        TherapyRequest request = new TherapyRequest(
            UUID.randomUUID(),
            UUID.randomUUID(),
            "PAT-9003",
            "Pseudomonas aeruginosa",
            false
        );

        assertThrows(IllegalStateException.class, request::approve);

        request.markAnalyzing();
        request.markProposalReady();
        request.approve();

        assertEquals(RequestStatus.APPROVED, request.getStatus());
        assertThrows(IllegalStateException.class, request::reject);
    }
}
