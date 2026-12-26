package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.domain.enums.PhageLifecycleType;
import com.phagematch.infrastructure.persistence.entity.PhageStrainJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PhageStrainJpaRepository extends JpaRepository<PhageStrainJpaEntity, UUID> {
    List<PhageStrainJpaEntity> findByTargetSpeciesAndLifecycleType(
        String targetSpecies,
        PhageLifecycleType lifecycleType
    );
}
