package com.phagematch.worker;

import com.phagematch.application.common.interfaces.AnalyzeRequestMessage;
import com.phagematch.application.common.interfaces.GenomicChecksumService;
import com.phagematch.application.matching.CocktailMatchingStrategy;
import com.phagematch.application.matching.StrictGenomicMatchStrategy;
import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailComponent;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;
import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.infrastructure.persistence.entity.BacterialIsolateJpaEntity;
import com.phagematch.infrastructure.persistence.entity.CocktailComponentJpaEntity;
import com.phagematch.infrastructure.persistence.entity.CocktailProposalJpaEntity;
import com.phagematch.infrastructure.persistence.entity.GenomicSequenceJpaEntity;
import com.phagematch.infrastructure.persistence.entity.PhageStrainJpaEntity;
import com.phagematch.infrastructure.persistence.entity.TherapyRequestJpaEntity;
import com.phagematch.infrastructure.persistence.repository.BacterialIsolateJpaRepository;
import com.phagematch.infrastructure.persistence.repository.CocktailProposalJpaRepository;
import com.phagematch.infrastructure.persistence.repository.GenomicSequenceJpaRepository;
import com.phagematch.infrastructure.persistence.repository.PhageStrainJpaRepository;
import com.phagematch.infrastructure.persistence.repository.TherapyRequestJpaRepository;
import com.phagematch.worker.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PhageAnalysisWorker {

    private static final Logger log = LoggerFactory.getLogger(PhageAnalysisWorker.class);

    private final TherapyRequestJpaRepository therapyRequestRepository;
    private final BacterialIsolateJpaRepository isolateRepository;
    private final GenomicSequenceJpaRepository genomicSequenceRepository;
    private final PhageStrainJpaRepository phageStrainRepository;
    private final CocktailProposalJpaRepository cocktailProposalRepository;
    private final GenomicChecksumService genomicChecksumService;
    private final Map<String, CocktailMatchingStrategy> strategiesByName;

    public PhageAnalysisWorker(
        TherapyRequestJpaRepository therapyRequestRepository,
        BacterialIsolateJpaRepository isolateRepository,
        GenomicSequenceJpaRepository genomicSequenceRepository,
        PhageStrainJpaRepository phageStrainRepository,
        CocktailProposalJpaRepository cocktailProposalRepository,
        GenomicChecksumService genomicChecksumService,
        List<CocktailMatchingStrategy> strategies
    ) {
        this.therapyRequestRepository = therapyRequestRepository;
        this.isolateRepository = isolateRepository;
        this.genomicSequenceRepository = genomicSequenceRepository;
        this.phageStrainRepository = phageStrainRepository;
        this.cocktailProposalRepository = cocktailProposalRepository;
        this.genomicChecksumService = genomicChecksumService;
        this.strategiesByName = strategies.stream()
            .collect(Collectors.toMap(
                strategy -> strategy.getStrategyName().toUpperCase(Locale.ROOT),
                Function.identity()
            ));
    }

    @Transactional
    @RabbitListener(queues = RabbitMqConfig.PHAGE_ANALYSIS_QUEUE)
    public void handleAnalyzeRequest(AnalyzeRequestMessage message) {
        if (message == null || message.therapyRequestId() == null) {
            log.error("Received invalid phage analysis message: {}", message);
            throw new AmqpRejectAndDontRequeueException("AnalyzeRequestMessage and therapyRequestId are required.");
        }

        TherapyRequestJpaEntity requestEntity = therapyRequestRepository.findById(message.therapyRequestId())
            .orElseThrow(() -> {
                log.error("TherapyRequest '{}' not found for analysis.", message.therapyRequestId());
                return new AmqpRejectAndDontRequeueException(
                    "TherapyRequest not found: " + message.therapyRequestId()
                );
            });

        UUID isolateId = requestEntity.getIsolate().getId();
        BacterialIsolateJpaEntity isolateEntity = isolateRepository.findById(isolateId)
            .orElseThrow(() -> {
                log.error("BacterialIsolate '{}' not found for TherapyRequest '{}'.", isolateId, requestEntity.getId());
                return new AmqpRejectAndDontRequeueException("BacterialIsolate not found: " + isolateId);
            });

        UUID sequenceId = isolateEntity.getGenomicSequence().getId();
        GenomicSequenceJpaEntity sequenceEntity = genomicSequenceRepository.findById(sequenceId)
            .orElseThrow(() -> {
                log.error("GenomicSequence '{}' not found for BacterialIsolate '{}'.", sequenceId, isolateId);
                return new AmqpRejectAndDontRequeueException("GenomicSequence not found: " + sequenceId);
            });

        String rawFasta = sequenceEntity.getSequence().getRawValue();
        if (!genomicChecksumService.verifySha256(rawFasta, sequenceEntity.getSha256Checksum())) {
            log.error(
                "SHA-256 checksum verification failed for GenomicSequence '{}' (TherapyRequest '{}').",
                sequenceId,
                requestEntity.getId()
            );
            throw new AmqpRejectAndDontRequeueException("Genomic sequence checksum verification failed.");
        }

        TherapyRequest domainRequest = toDomainRequest(requestEntity);
        transitionToProposalReady(domainRequest);

        BacterialIsolate domainIsolate = toDomainIsolate(isolateEntity);
        List<PhageStrainJpaEntity> strainEntities = phageStrainRepository.findAll();
        Map<UUID, PhageStrainJpaEntity> strainEntityById = strainEntities.stream()
            .collect(Collectors.toMap(PhageStrainJpaEntity::getId, Function.identity()));

        List<PhageStrain> domainCandidates = strainEntities.stream()
            .map(PhageAnalysisWorker::toDomainPhageStrain)
            .toList();

        CocktailMatchingStrategy strategy = resolveStrategy(message.strategyName());
        CocktailProposal domainProposal = strategy.generateProposal(domainRequest, domainIsolate, domainCandidates);

        CocktailProposalJpaEntity proposalEntity = toJpaProposal(domainProposal, requestEntity, strainEntityById);
        cocktailProposalRepository.save(proposalEntity);

        requestEntity.setStatus(domainRequest.getStatus());
        therapyRequestRepository.save(requestEntity);
    }

    private CocktailMatchingStrategy resolveStrategy(String requestedStrategyName) {
        if (requestedStrategyName != null && !requestedStrategyName.isBlank()) {
            CocktailMatchingStrategy matched = strategiesByName.get(requestedStrategyName.trim().toUpperCase(Locale.ROOT));
            if (matched != null) {
                return matched;
            }
        }

        CocktailMatchingStrategy fallback = strategiesByName.get(StrictGenomicMatchStrategy.STRATEGY_NAME);
        if (fallback == null) {
            throw new AmqpRejectAndDontRequeueException("Default matching strategy STRICT_GENOMIC is not configured.");
        }
        return fallback;
    }

    private static void transitionToProposalReady(TherapyRequest domainRequest) {
        try {
            if (domainRequest.getStatus() == RequestStatus.PENDING) {
                domainRequest.markAnalyzing();
            }
            domainRequest.markProposalReady();
        } catch (IllegalStateException ex) {
            log.error("Invalid status transition for TherapyRequest '{}': {}", domainRequest.getId(), ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
    }

    private static TherapyRequest toDomainRequest(TherapyRequestJpaEntity entity) {
        return TherapyRequest.reconstitute(
            entity.getId(),
            entity.getCreatedAtUtc(),
            entity.getHospital().getId(),
            entity.getIsolate().getId(),
            entity.getPatientExternalId(),
            entity.getTargetBacterium(),
            entity.isCritical(),
            entity.getStatus()
        );
    }

    private static BacterialIsolate toDomainIsolate(BacterialIsolateJpaEntity entity) {
        return BacterialIsolate.reconstitute(
            entity.getId(),
            entity.getCreatedAtUtc(),
            entity.getHospital().getId(),
            entity.getSpeciesName(),
            entity.getResistanceProfile(),
            entity.getGenomicSequence().getId()
        );
    }

    private static PhageStrain toDomainPhageStrain(PhageStrainJpaEntity entity) {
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

    private static CocktailProposalJpaEntity toJpaProposal(
        CocktailProposal domainProposal,
        TherapyRequestJpaEntity requestEntity,
        Map<UUID, PhageStrainJpaEntity> strainEntityById
    ) {
        CocktailProposalJpaEntity proposalEntity = new CocktailProposalJpaEntity(
            domainProposal.getId(),
            domainProposal.getCreatedAtUtc(),
            requestEntity,
            domainProposal.getStrategyUsed(),
            domainProposal.getGeneratedAtUtc(),
            domainProposal.isApproved()
        );

        for (CocktailComponent component : domainProposal.getComponents()) {
            PhageStrainJpaEntity strainEntity = strainEntityById.get(component.getPhageStrainId());
            proposalEntity.getComponents().add(new CocktailComponentJpaEntity(
                component.getId(),
                component.getCreatedAtUtc(),
                proposalEntity,
                strainEntity,
                component.getVialsCount(),
                component.getMatchScore()
            ));
        }

        return proposalEntity;
    }
}
