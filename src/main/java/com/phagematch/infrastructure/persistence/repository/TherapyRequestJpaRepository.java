package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.infrastructure.persistence.entity.TherapyRequestJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TherapyRequestJpaRepository extends JpaRepository<TherapyRequestJpaEntity, UUID> {
    List<TherapyRequestJpaEntity> findByStatus(RequestStatus status);
}
