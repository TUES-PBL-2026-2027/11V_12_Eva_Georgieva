package com.phagematch.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "audit_logs",
    indexes = {
        @Index(name = "idx_audit_logs_entity", columnList = "entity_name, entity_id"),
        @Index(name = "idx_audit_logs_timestamp", columnList = "timestamp_utc")
    }
)
public class AuditLogJpaEntity {

    @Id
    private UUID id;

    @Column(name = "entity_name", nullable = false, length = 128)
    private String entityName;

    @Column(name = "entity_id", nullable = false, length = 128)
    private String entityId;

    @Column(name = "action", nullable = false, length = 32)
    private String action;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "old_values", columnDefinition = "jsonb")
    private String oldValues;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "new_values", columnDefinition = "jsonb")
    private String newValues;

    @Column(name = "user_email", nullable = false, length = 256)
    private String userEmail;

    @Column(name = "timestamp_utc", nullable = false)
    private Instant timestampUtc;

    protected AuditLogJpaEntity() {
    }

    public AuditLogJpaEntity(
        UUID id,
        String entityName,
        String entityId,
        String action,
        String oldValues,
        String newValues,
        String userEmail,
        Instant timestampUtc
    ) {
        this.id = id;
        this.entityName = entityName;
        this.entityId = entityId;
        this.action = action;
        this.oldValues = oldValues;
        this.newValues = newValues;
        this.userEmail = userEmail;
        this.timestampUtc = timestampUtc;
    }

    public UUID getId() {
        return id;
    }

    public String getEntityName() {
        return entityName;
    }

    public String getEntityId() {
        return entityId;
    }

    public String getAction() {
        return action;
    }

    public String getOldValues() {
        return oldValues;
    }

    public String getNewValues() {
        return newValues;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public Instant getTimestampUtc() {
        return timestampUtc;
    }
}
