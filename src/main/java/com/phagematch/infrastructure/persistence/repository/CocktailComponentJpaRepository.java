package com.phagematch.infrastructure.persistence.repository;

import com.phagematch.infrastructure.persistence.entity.CocktailComponentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CocktailComponentJpaRepository extends JpaRepository<CocktailComponentJpaEntity, UUID> {
}
