package com.phagematch.api.controller;

import com.phagematch.api.dto.CocktailComponentResponse;
import com.phagematch.api.dto.CocktailProposalResponse;
import com.phagematch.api.dto.SubmitTherapyRequest;
import com.phagematch.api.dto.TherapyRequestResponse;
import com.phagematch.application.common.interfaces.AnalyzeRequestMessage;
import com.phagematch.application.common.interfaces.GenomicChecksumService;
import com.phagematch.application.common.interfaces.MessagePublisher;
import com.phagematch.application.matching.StrictGenomicMatchStrategy;
import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailComponent;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.GenomicSequence;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;
import com.phagematch.domain.valueobjects.FastaSequence;
import com.phagematch.infrastructure.persistence.entity.BacterialIsolateJpaEntity;
import com.phagematch.infrastructure.persistence.entity.CocktailComponentJpaEntity;
import com.phagematch.infrastructure.persistence.entity.CocktailProposalJpaEntity;
import com.phagematch.infrastructure.persistence.entity.GenomicSequenceJpaEntity;
import com.phagematch.infrastructure.persistence.entity.HospitalJpaEntity;
import com.phagematch.infrastructure.persistence.entity.PhageStrainJpaEntity;
import com.phagematch.infrastructure.persistence.entity.TherapyRequestJpaEntity;
import com.phagematch.infrastructure.persistence.repository.BacterialIsolateJpaRepository;
import com.phagematch.infrastructure.persistence.repository.CocktailProposalJpaRepository;
import com.phagematch.infrastructure.persistence.repository.GenomicSequenceJpaRepository;
import com.phagematch.infrastructure.persistence.repository.HospitalJpaRepository;
import com.phagematch.infrastructure.persistence.repository.PhageStrainJpaRepository;
import com.phagematch.infrastructure.persistence.repository.TherapyRequestJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/requests")
@Tag(name = "Therapy Requests", description = "Phage therapy requests, cocktail proposals, and approvals")
public class TherapyRequestController {

    private final TherapyRequestJpaRepository therapyRequestRepository;
    private final HospitalJpaRepository hospitalRepository;
    private final GenomicSequenceJpaRepository genomicSequenceRepository;
    private final BacterialIsolateJpaRepository isolateRepository;
    private final CocktailProposalJpaRepository cocktailProposalRepository;
    private final PhageStrainJpaRepository phageStrainRepository;
    private final GenomicChecksumService genomicChecksumService;
    private final MessagePublisher messagePublisher;

    public TherapyRequestController(
        TherapyRequestJpaRepository therapyRequestRepository,
        HospitalJpaRepository hospitalRepository,
        GenomicSequenceJpaRepository genomicSequenceRepository,
        BacterialIsolateJpaRepository isolateRepository,
        CocktailProposalJpaRepository cocktailProposalRepository,
        PhageStrainJpaRepository phageStrainRepository,
        GenomicChecksumService genomicChecksumService,
        MessagePublisher messagePublisher
    ) {
        this.therapyRequestRepository = therapyRequestRepository;
        this.hospitalRepository = hospitalRepository;
        this.genomicSequenceRepository = genomicSequenceRepository;
        this.isolateRepository = isolateRepository;
        this.cocktailProposalRepository = cocktailProposalRepository;
        this.phageStrainRepository = phageStrainRepository;
        this.genomicChecksumService = genomicChecksumService;
        this.messagePublisher = messagePublisher;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TherapyRequestResponse> submitRequest(
        @Valid @RequestBody SubmitTherapyRequest request
    ) {
        HospitalJpaEntity hospital = hospitalRepository.findById(request.hospitalId())
            .orElseThrow(() -> new EntityNotFoundException("Hospital not found: " + request.hospitalId()));

        FastaSequence fastaSequence = new FastaSequence(request.fastaSequence());
        String checksum = genomicChecksumService.computeSha256(fastaSequence.getRawValue());
        GenomicSequence domainSequence = new GenomicSequence(fastaSequence, checksum);

        GenomicSequenceJpaEntity savedSequence = genomicSequenceRepository.save(new GenomicSequenceJpaEntity(
            domainSequence.getId(),
            domainSequence.getCreatedAtUtc(),
            domainSequence.getSequence(),
            domainSequence.getSha256Checksum()
        ));

        BacterialIsolate domainIsolate = new BacterialIsolate(
            hospital.getId(),
            request.speciesName(),
            request.resistanceProfile(),
            savedSequence.getId()
        );

        BacterialIsolateJpaEntity savedIsolate = isolateRepository.save(new BacterialIsolateJpaEntity(
            domainIsolate.getId(),
            domainIsolate.getCreatedAtUtc(),
            hospital,
            domainIsolate.getSpeciesName(),
            domainIsolate.getResistanceProfile(),
            savedSequence
        ));

        TherapyRequest domainRequest = new TherapyRequest(
            hospital.getId(),
            savedIsolate.getId(),
            request.patientExternalId(),
            domainIsolate.getSpeciesName(),
            request.critical()
        );

        TherapyRequestJpaEntity savedRequest = therapyRequestRepository.save(new TherapyRequestJpaEntity(
            domainRequest.getId(),
            domainRequest.getCreatedAtUtc(),
            hospital,
            savedIsolate,
            domainRequest.getPatientExternalId(),
            domainRequest.getTargetBacterium(),
            domainRequest.isCritical(),
            domainRequest.getStatus()
        ));

        String strategyName = (request.strategyName() == null || request.strategyName().isBlank())
            ? StrictGenomicMatchStrategy.STRATEGY_NAME
            : request.strategyName().trim();

        publishAfterCommit(new AnalyzeRequestMessage(savedRequest.getId(), strategyName));

        return ResponseEntity
            .created(URI.create("/api/requests/" + savedRequest.getId()))
            .body(toResponse(savedRequest, null));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public TherapyRequestResponse getRequest(@PathVariable UUID id) {
        TherapyRequestJpaEntity requestEntity = therapyRequestRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Therapy request not found: " + id));

        CocktailProposalJpaEntity proposalEntity = findLatestProposal(id);
        return toResponse(requestEntity, proposalEntity);
    }

    @PostMapping("/{id}/approve")
    @Transactional
    public TherapyRequestResponse approveRequest(@PathVariable UUID id) {
        TherapyRequestJpaEntity requestEntity = therapyRequestRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Therapy request not found: " + id));

        TherapyRequest domainRequest = TherapyRequest.reconstitute(
            requestEntity.getId(),
            requestEntity.getCreatedAtUtc(),
            requestEntity.getHospital().getId(),
            requestEntity.getIsolate().getId(),
            requestEntity.getPatientExternalId(),
            requestEntity.getTargetBacterium(),
            requestEntity.isCritical(),
            requestEntity.getStatus()
        );
        domainRequest.approve();

        CocktailProposalJpaEntity proposalEntity = findLatestProposal(id);
        if (proposalEntity == null) {
            throw new EntityNotFoundException("No cocktail proposal found for therapy request: " + id);
        }

        CocktailProposal domainProposal = toDomainProposal(proposalEntity);
        domainProposal.approve();

        for (CocktailComponentJpaEntity componentEntity : proposalEntity.getComponents()) {
            PhageStrainJpaEntity strainEntity = componentEntity.getPhageStrain();
            PhageStrain domainPhage = toDomainPhage(strainEntity);
            domainPhage.reserveVials(componentEntity.getVialsCount());

            strainEntity.setAvailableVials(domainPhage.getAvailableVials());
            phageStrainRepository.saveAndFlush(strainEntity);
        }

        proposalEntity.setApproved(true);
        cocktailProposalRepository.save(proposalEntity);

        requestEntity.setStatus(domainRequest.getStatus());
        therapyRequestRepository.save(requestEntity);

        return toResponse(requestEntity, proposalEntity);
    }

    private CocktailProposalJpaEntity findLatestProposal(UUID therapyRequestId) {
        return cocktailProposalRepository.findByTherapyRequestId(therapyRequestId).stream()
            .max(Comparator.comparing(CocktailProposalJpaEntity::getGeneratedAtUtc))
            .orElse(null);
    }

    private void publishAfterCommit(AnalyzeRequestMessage message) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    messagePublisher.publishAnalyzeRequest(message);
                }
            });
        } else {
            messagePublisher.publishAnalyzeRequest(message);
        }
    }

    private static CocktailProposal toDomainProposal(CocktailProposalJpaEntity entity) {
        List<CocktailComponent> components = entity.getComponents().stream()
            .map(c -> CocktailComponent.reconstitute(
                c.getId(),
                c.getCreatedAtUtc(),
                entity.getId(),
                c.getPhageStrain().getId(),
                c.getVialsCount(),
                c.getMatchScore()
            ))
            .toList();

        return CocktailProposal.reconstitute(
            entity.getId(),
            entity.getCreatedAtUtc(),
            entity.getTherapyRequest().getId(),
            entity.getStrategyUsed(),
            entity.getGeneratedAtUtc(),
            entity.isApproved(),
            components
        );
    }

    private static PhageStrain toDomainPhage(PhageStrainJpaEntity entity) {
        return PhageStrain.reconstitute(
            entity.getId(),
            entity.getCreatedAtUtc(),
            entity.getBiobank().getId(),
            entity.getStrainCode(),
            entity.getTargetSpecies(),
            entity.getLifecycleType(),
            entity.isHasToxinGenes(),
            entity.getAvailableVials(),
            entity.getExpirationDateUtc(),
            entity.getGenomicSequence().getId(),
            entity.getVersion()
        );
    }

    private static TherapyRequestResponse toResponse(
        TherapyRequestJpaEntity requestEntity,
        CocktailProposalJpaEntity proposalEntity
    ) {
        CocktailProposalResponse proposalResponse = proposalEntity == null ? null : new CocktailProposalResponse(
            proposalEntity.getId(),
            proposalEntity.getStrategyUsed(),
            proposalEntity.getGeneratedAtUtc(),
            proposalEntity.isApproved(),
            proposalEntity.getComponents().stream()
                .map(c -> new CocktailComponentResponse(
                    c.getPhageStrain().getId(),
                    c.getPhageStrain().getStrainCode(),
                    c.getVialsCount(),
                    c.getMatchScore()
                ))
                .toList()
        );

        return new TherapyRequestResponse(
            requestEntity.getId(),
            requestEntity.getHospital().getId(),
            requestEntity.getIsolate().getId(),
            requestEntity.getTargetBacterium(),
            requestEntity.isCritical(),
            requestEntity.getStatus(),
            requestEntity.getCreatedAtUtc(),
            proposalResponse
        );
    }
}
