package com.phagematch.api.controller;

import com.phagematch.api.dto.BiobankResponse;
import com.phagematch.api.dto.CreateBiobankRequest;
import com.phagematch.domain.entities.Biobank;
import com.phagematch.infrastructure.persistence.entity.BiobankJpaEntity;
import com.phagematch.infrastructure.persistence.repository.BiobankJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/biobanks")
@Tag(name = "Biobanks", description = "Phage biobank management")
public class BiobankController {

    private final BiobankJpaRepository biobankRepository;

    public BiobankController(BiobankJpaRepository biobankRepository) {
        this.biobankRepository = biobankRepository;
    }

    @PostMapping
    public ResponseEntity<BiobankResponse> createBiobank(@Valid @RequestBody CreateBiobankRequest request) {
        Biobank domainBiobank = new Biobank(
            request.name(),
            request.country(),
            request.apiContactEmail()
        );

        BiobankJpaEntity entity = new BiobankJpaEntity(
            domainBiobank.getId(),
            domainBiobank.getCreatedAtUtc(),
            domainBiobank.getName(),
            domainBiobank.getCountry(),
            domainBiobank.getApiContactEmail()
        );

        BiobankJpaEntity saved = biobankRepository.save(entity);
        BiobankResponse response = new BiobankResponse(
            saved.getId(),
            saved.getName(),
            saved.getCountry(),
            saved.getApiContactEmail(),
            saved.getCreatedAtUtc()
        );

        return ResponseEntity
            .created(URI.create("/api/biobanks/" + saved.getId()))
            .body(response);
    }
}
