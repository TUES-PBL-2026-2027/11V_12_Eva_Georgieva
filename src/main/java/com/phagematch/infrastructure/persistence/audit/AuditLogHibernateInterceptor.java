package com.phagematch.infrastructure.persistence.audit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.phagematch.infrastructure.persistence.entity.AuditLogJpaEntity;
import org.hibernate.Interceptor;
import org.hibernate.Transaction;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.type.Type;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Component
public class AuditLogHibernateInterceptor implements Interceptor {

    private static final String DEFAULT_SYSTEM_USER = "system";
    private static final String REDACTED_VALUE = "[REDACTED]";
    private static final Set<String> REDACTED_PROPERTIES = Set.of("passwordHash", "patientExternalId");

    private static final String INSERT_AUDIT_SQL = """
        INSERT INTO audit_logs (id, entity_name, entity_id, action, old_values, new_values, user_email, timestamp_utc)
        VALUES (?, ?, ?, ?, cast(? as jsonb), cast(? as jsonb), ?, ?)
        """;

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final ThreadLocal<List<PendingAudit>> pendingAudits = ThreadLocal.withInitial(ArrayList::new);

    public AuditLogHibernateInterceptor(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean onSave(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        if (entity instanceof AuditLogJpaEntity) {
            return false;
        }

        pendingAudits.get().add(new PendingAudit(
            UUID.randomUUID(),
            entity.getClass().getSimpleName(),
            String.valueOf(id),
            "Added",
            null,
            serializeAll(propertyNames, state),
            DEFAULT_SYSTEM_USER,
            Instant.now()
        ));
        return false;
    }

    @Override
    public boolean onFlushDirty(
        Object entity,
        Object id,
        Object[] currentState,
        Object[] previousState,
        String[] propertyNames,
        Type[] types
    ) {
        if (entity instanceof AuditLogJpaEntity || previousState == null) {
            return false;
        }

        Map<String, Object> oldValues = new LinkedHashMap<>();
        Map<String, Object> newValues = new LinkedHashMap<>();

        for (int i = 0; i < propertyNames.length; i++) {
            if (!Objects.equals(previousState[i], currentState[i])) {
                String name = propertyNames[i];
                oldValues.put(name, sanitizeValue(name, previousState[i]));
                newValues.put(name, sanitizeValue(name, currentState[i]));
            }
        }

        if (!newValues.isEmpty()) {
            pendingAudits.get().add(new PendingAudit(
                UUID.randomUUID(),
                entity.getClass().getSimpleName(),
                String.valueOf(id),
                "Modified",
                toJson(oldValues),
                toJson(newValues),
                DEFAULT_SYSTEM_USER,
                Instant.now()
            ));
        }
        return false;
    }

    @Override
    public void onDelete(Object entity, Object id, Object[] state, String[] propertyNames, Type[] types) {
        if (entity instanceof AuditLogJpaEntity) {
            return;
        }

        pendingAudits.get().add(new PendingAudit(
            UUID.randomUUID(),
            entity.getClass().getSimpleName(),
            String.valueOf(id),
            "Deleted",
            serializeAll(propertyNames, state),
            null,
            DEFAULT_SYSTEM_USER,
            Instant.now()
        ));
    }

    @Override
    public void postFlush(Iterator<Object> entities) {
        List<PendingAudit> entries = pendingAudits.get();
        if (entries.isEmpty()) {
            return;
        }

        List<PendingAudit> snapshot = List.copyOf(entries);
        entries.clear();

        jdbcTemplate.batchUpdate(
            INSERT_AUDIT_SQL,
            snapshot,
            snapshot.size(),
            (ps, entry) -> {
                ps.setObject(1, entry.id());
                ps.setString(2, entry.entityName());
                ps.setString(3, entry.entityId());
                ps.setString(4, entry.action());
                ps.setString(5, entry.oldValues());
                ps.setString(6, entry.newValues());
                ps.setString(7, entry.userEmail());
                ps.setTimestamp(8, Timestamp.from(entry.timestampUtc()));
            }
        );
    }

    @Override
    public void afterTransactionCompletion(Transaction tx) {
        pendingAudits.remove();
    }

    private String serializeAll(String[] propertyNames, Object[] state) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (int i = 0; i < propertyNames.length; i++) {
            String name = propertyNames[i];
            if (state[i] instanceof Collection<?>) {
                continue;
            }
            values.put(name, sanitizeValue(name, state[i]));
        }
        return toJson(values);
    }

    private Object sanitizeValue(String propertyName, Object value) {
        if (REDACTED_PROPERTIES.contains(propertyName)) {
            return REDACTED_VALUE;
        }
        if (value == null) {
            return null;
        }
        if (value instanceof HibernateProxy proxy) {
            return proxy.getHibernateLazyInitializer().getEntityName()
                + "#" + proxy.getHibernateLazyInitializer().getIdentifier();
        }
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        if (value instanceof Enum<?> || value instanceof UUID || value instanceof Instant) {
            return value.toString();
        }
        return String.valueOf(value);
    }

    private String toJson(Map<String, Object> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize audit log payload.", ex);
        }
    }

    private record PendingAudit(
        UUID id,
        String entityName,
        String entityId,
        String action,
        String oldValues,
        String newValues,
        String userEmail,
        Instant timestampUtc
    ) {
    }
}
