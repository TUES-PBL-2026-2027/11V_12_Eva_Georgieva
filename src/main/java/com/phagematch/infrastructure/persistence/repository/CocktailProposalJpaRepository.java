package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.CocktailProposalJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CocktailProposalJpaRepository extends JpaRepository<CocktailProposalJpaEntity, UUID> {
    List<CocktailProposalJpaEntity> findByTherapyRequestId(UUID therapyRequestId);
}
