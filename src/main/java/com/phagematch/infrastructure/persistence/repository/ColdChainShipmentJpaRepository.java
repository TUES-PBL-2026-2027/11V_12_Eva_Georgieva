package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.ColdChainShipmentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ColdChainShipmentJpaRepository extends JpaRepository<ColdChainShipmentJpaEntity, UUID> {
}
