package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.GenomicSequenceJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface GenomicSequenceJpaRepository extends JpaRepository<GenomicSequenceJpaEntity, UUID> {
}
