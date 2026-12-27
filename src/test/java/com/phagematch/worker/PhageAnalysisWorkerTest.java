package com.phagematch.worker;

import com.phagematch.application.common.interfaces.AnalyzeRequestMessage;
import com.phagematch.application.common.interfaces.GenomicChecksumService;
import com.phagematch.application.matching.BroadHostRangeStrategy;
import com.phagematch.application.matching.PhageValidationPipeline;
import com.phagematch.application.matching.StrictGenomicMatchStrategy;
import com.phagematch.domain.enums.PhageLifecycleType;
import com.phagematch.domain.enums.RequestStatus;
import com.phagematch.domain.valueobjects.FastaSequence;
import com.phagematch.infrastructure.persistence.entity.BacterialIsolateJpaEntity;
import com.phagematch.infrastructure.persistence.entity.BiobankJpaEntity;
import com.phagematch.infrastructure.persistence.entity.CocktailProposalJpaEntity;
import com.phagematch.infrastructure.persistence.entity.GenomicSequenceJpaEntity;
import com.phagematch.infrastructure.persistence.entity.HospitalJpaEntity;
import com.phagematch.infrastructure.persistence.entity.PhageStrainJpaEntity;
import com.phagematch.infrastructure.persistence.entity.TherapyRequestJpaEntity;
import com.phagematch.infrastructure.persistence.repository.BacterialIsolateJpaRepository;
import com.phagematch.infrastructure.persistence.repository.CocktailProposalJpaRepository;
import com.phagematch.infrastructure.persistence.repository.GenomicSequenceJpaRepository;
import com.phagematch.infrastructure.persistence.repository.PhageStrainJpaRepository;
import com.phagematch.infrastructure.persistence.repository.TherapyRequestJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhageAnalysisWorkerTest {

    @Mock
    private TherapyRequestJpaRepository therapyRequestRepository;
    @Mock
    private BacterialIsolateJpaRepository isolateRepository;
    @Mock
    private GenomicSequenceJpaRepository genomicSequenceRepository;
    @Mock
    private PhageStrainJpaRepository phageStrainRepository;
    @Mock
    private CocktailProposalJpaRepository cocktailProposalRepository;
    @Mock
    private GenomicChecksumService genomicChecksumService;

    private PhageAnalysisWorker worker;

    @BeforeEach
    void setUp() {
        PhageValidationPipeline pipeline = new PhageValidationPipeline();
        worker = new PhageAnalysisWorker(
            therapyRequestRepository,
            isolateRepository,
            genomicSequenceRepository,
            phageStrainRepository,
            cocktailProposalRepository,
            genomicChecksumService,
            List.of(
                new StrictGenomicMatchStrategy(pipeline),
                new BroadHostRangeStrategy(pipeline)
            )
        );
    }

    @Test
    void shouldAnalyzeValidRequestSaveProposalAndMarkProposalReady() {
        UUID requestId = UUID.randomUUID();
        TestFixture fixture = createFixture(requestId);

        when(therapyRequestRepository.findById(requestId)).thenReturn(Optional.of(fixture.request()));
        when(isolateRepository.findById(fixture.isolate().getId())).thenReturn(Optional.of(fixture.isolate()));
        when(genomicSequenceRepository.findById(fixture.isolateSequence().getId()))
            .thenReturn(Optional.of(fixture.isolateSequence()));
        when(genomicChecksumService.verifySha256(
            fixture.isolateSequence().getSequence().getRawValue(),
            fixture.isolateSequence().getSha256Checksum()
        )).thenReturn(true);
        when(phageStrainRepository.findAll()).thenReturn(List.of(fixture.phageStrain()));

        worker.handleAnalyzeRequest(new AnalyzeRequestMessage(requestId, "STRICT_GENOMIC"));

        ArgumentCaptor<CocktailProposalJpaEntity> proposalCaptor =
            ArgumentCaptor.forClass(CocktailProposalJpaEntity.class);
        verify(cocktailProposalRepository).save(proposalCaptor.capture());

        CocktailProposalJpaEntity savedProposal = proposalCaptor.getValue();
        assertEquals("STRICT_GENOMIC", savedProposal.getStrategyUsed());
        assertEquals(1, savedProposal.getComponents().size());
        assertEquals(fixture.phageStrain().getId(), savedProposal.getComponents().getFirst().getPhageStrain().getId());

        assertEquals(RequestStatus.PROPOSAL_READY, fixture.request().getStatus());
        verify(therapyRequestRepository).save(fixture.request());
    }

    @Test
    void shouldRejectWithoutRequeueWhenSha256ChecksumIsInvalid() {
        UUID requestId = UUID.randomUUID();
        TestFixture fixture = createFixture(requestId);

        when(therapyRequestRepository.findById(requestId)).thenReturn(Optional.of(fixture.request()));
        when(isolateRepository.findById(fixture.isolate().getId())).thenReturn(Optional.of(fixture.isolate()));
        when(genomicSequenceRepository.findById(fixture.isolateSequence().getId()))
            .thenReturn(Optional.of(fixture.isolateSequence()));
        when(genomicChecksumService.verifySha256(
            fixture.isolateSequence().getSequence().getRawValue(),
            fixture.isolateSequence().getSha256Checksum()
        )).thenReturn(false);

        assertThrows(
            AmqpRejectAndDontRequeueException.class,
            () -> worker.handleAnalyzeRequest(new AnalyzeRequestMessage(requestId, "STRICT_GENOMIC"))
        );

        assertEquals(RequestStatus.PENDING, fixture.request().getStatus());
        verifyNoInteractions(phageStrainRepository, cocktailProposalRepository);
    }

    @Test
    void shouldRejectWithoutRequeueWhenTherapyRequestDoesNotExist() {
        UUID missingId = UUID.randomUUID();
        when(therapyRequestRepository.findById(missingId)).thenReturn(Optional.empty());

        assertThrows(
            AmqpRejectAndDontRequeueException.class,
            () -> worker.handleAnalyzeRequest(new AnalyzeRequestMessage(missingId, "STRICT_GENOMIC"))
        );

        verifyNoInteractions(isolateRepository, genomicSequenceRepository, phageStrainRepository, cocktailProposalRepository);
    }

    private static TestFixture createFixture(UUID requestId) {
        Instant now = Instant.now();
        HospitalJpaEntity hospital = new HospitalJpaEntity(
            UUID.randomUUID(), now, "UMHATEM Pirogov", "Sofia", "BG-LIC-1"
        );
        BiobankJpaEntity biobank = new BiobankJpaEntity(
            UUID.randomUUID(), now, "Sofia Phage Bank", "Bulgaria", "api@phagebank.bg"
        );
        GenomicSequenceJpaEntity isolateSeq = new GenomicSequenceJpaEntity(
            UUID.randomUUID(), now, new FastaSequence(">isolate\nATCGATCG"), "abc123"
        );
        GenomicSequenceJpaEntity phageSeq = new GenomicSequenceJpaEntity(
            UUID.randomUUID(), now, new FastaSequence(">phage\nATCGATCG"), "def456"
        );
        BacterialIsolateJpaEntity isolate = new BacterialIsolateJpaEntity(
            UUID.randomUUID(), now, hospital, "Pseudomonas aeruginosa", "MDR", isolateSeq
        );
        TherapyRequestJpaEntity request = new TherapyRequestJpaEntity(
            requestId, now, hospital, isolate, "PAT-777", "Pseudomonas aeruginosa", true, RequestStatus.PENDING
        );
        PhageStrainJpaEntity phage = new PhageStrainJpaEntity(
            UUID.randomUUID(),
            now,
            biobank,
            "PHG-PA-01",
            "Pseudomonas aeruginosa",
            PhageLifecycleType.LYTIC,
            false,
            10,
            now.plus(120, ChronoUnit.DAYS),
            phageSeq,
            0L
        );

        return new TestFixture(request, isolate, isolateSeq, phage);
    }

    private record TestFixture(
        TherapyRequestJpaEntity request,
        BacterialIsolateJpaEntity isolate,
        GenomicSequenceJpaEntity isolateSequence,
        PhageStrainJpaEntity phageStrain
    ) {
    }
}
