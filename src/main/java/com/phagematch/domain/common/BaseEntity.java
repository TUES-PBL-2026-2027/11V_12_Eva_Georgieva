package com.phagematch.domain.common;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public abstract class BaseEntity {

    private final UUID id;
    private final Instant createdAtUtc;
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected BaseEntity() {
        this.id = UUID.randomUUID();
        this.createdAtUtc = Instant.now();
    }

    protected BaseEntity(UUID id, Instant createdAtUtc) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.createdAtUtc = Objects.requireNonNull(createdAtUtc, "createdAtUtc must not be null");
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    protected void addDomainEvent(DomainEvent domainEvent) {
        Objects.requireNonNull(domainEvent, "domainEvent must not be null");
        domainEvents.add(domainEvent);
    }

    public void clearDomainEvents() {
        domainEvents.clear();
    }
}
