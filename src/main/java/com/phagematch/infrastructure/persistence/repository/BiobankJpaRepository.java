package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.BiobankJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BiobankJpaRepository extends JpaRepository<BiobankJpaEntity, UUID> {
}
