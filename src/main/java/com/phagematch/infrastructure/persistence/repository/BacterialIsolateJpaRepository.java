package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.BacterialIsolateJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BacterialIsolateJpaRepository extends JpaRepository<BacterialIsolateJpaEntity, UUID> {
}
