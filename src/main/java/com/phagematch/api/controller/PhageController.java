package com.phagematch.api.controller;

import com.phagematch.api.dto.PhageResponse;
import com.phagematch.api.dto.RegisterPhageRequest;
import com.phagematch.application.common.interfaces.GenomicChecksumService;
import com.phagematch.domain.entities.GenomicSequence;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.valueobjects.FastaSequence;
import com.phagematch.infrastructure.persistence.entity.BiobankJpaEntity;
import com.phagematch.infrastructure.persistence.entity.GenomicSequenceJpaEntity;
import com.phagematch.infrastructure.persistence.entity.PhageStrainJpaEntity;
import com.phagematch.infrastructure.persistence.repository.BiobankJpaRepository;
import com.phagematch.infrastructure.persistence.repository.GenomicSequenceJpaRepository;
import com.phagematch.infrastructure.persistence.repository.PhageStrainJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/phages")
@Tag(name = "Phages", description = "Bacteriophage strain registry and inventory")
public class PhageController {

    private final PhageStrainJpaRepository phageStrainRepository;
    private final BiobankJpaRepository biobankRepository;
    private final GenomicSequenceJpaRepository genomicSequenceRepository;
    private final GenomicChecksumService genomicChecksumService;

    public PhageController(
        PhageStrainJpaRepository phageStrainRepository,
        BiobankJpaRepository biobankRepository,
        GenomicSequenceJpaRepository genomicSequenceRepository,
        GenomicChecksumService genomicChecksumService
    ) {
        this.phageStrainRepository = phageStrainRepository;
        this.biobankRepository = biobankRepository;
        this.genomicSequenceRepository = genomicSequenceRepository;
        this.genomicChecksumService = genomicChecksumService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<PhageResponse> registerPhage(@Valid @RequestBody RegisterPhageRequest request) {
        BiobankJpaEntity biobank = biobankRepository.findById(request.biobankId())
            .orElseThrow(() -> new EntityNotFoundException("Biobank not found: " + request.biobankId()));

        FastaSequence fastaSequence = new FastaSequence(request.fastaSequence());
        String checksum = genomicChecksumService.computeSha256(fastaSequence.getRawValue());
        GenomicSequence domainSequence = new GenomicSequence(fastaSequence, checksum);

        GenomicSequenceJpaEntity savedSequence = genomicSequenceRepository.save(new GenomicSequenceJpaEntity(
            domainSequence.getId(),
            domainSequence.getCreatedAtUtc(),
            domainSequence.getSequence(),
            domainSequence.getSha256Checksum()
        ));

        PhageStrain domainPhage = new PhageStrain(
            biobank.getId(),
            request.strainCode(),
            request.targetSpecies(),
            request.lifecycleType(),
            request.hasToxinGenes(),
            request.availableVials(),
            request.expirationDateUtc(),
            savedSequence.getId()
        );

        PhageStrainJpaEntity savedPhage = phageStrainRepository.save(new PhageStrainJpaEntity(
            domainPhage.getId(),
            domainPhage.getCreatedAtUtc(),
            biobank,
            domainPhage.getStrainCode(),
            domainPhage.getTargetSpecies(),
            domainPhage.getLifecycleType(),
            domainPhage.isHasToxinGenes(),
            domainPhage.getAvailableVials(),
            domainPhage.getExpirationDateUtc(),
            savedSequence
        ));

        return ResponseEntity
            .created(URI.create("/api/phages/" + savedPhage.getId()))
            .body(toResponse(savedPhage));
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PhageResponse> listPhages(@RequestParam(defaultValue = "false") boolean onlyAvailable) {
        return phageStrainRepository.findAll().stream()
            .filter(strain -> !onlyAvailable || strain.getAvailableVials() > 0)
            .map(PhageController::toResponse)
            .toList();
    }

    private static PhageResponse toResponse(PhageStrainJpaEntity entity) {
        return new PhageResponse(
            entity.getId(),
            entity.getBiobank().getId(),
            entity.getStrainCode(),
            entity.getTargetSpecies(),
            entity.getLifecycleType(),
            entity.isHasToxinGenes(),
            entity.getAvailableVials(),
            entity.getExpirationDateUtc(),
            entity.getGenomicSequence().getSha256Checksum(),
            entity.getCreatedAtUtc()
        );
    }
}
