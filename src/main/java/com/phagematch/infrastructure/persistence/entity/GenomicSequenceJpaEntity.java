package com.phagematch.infrastructure.persistence.entity;

import com.phagematch.domain.valueobjects.FastaSequence;
import com.phagematch.infrastructure.persistence.converters.FastaSequenceConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "genomic_sequences",
    indexes = @Index(name = "idx_genomic_sequences_sha256", columnList = "sha256_checksum")
)
public class GenomicSequenceJpaEntity {

    @Id
    private UUID id;

    @Column(name = "created_at_utc", nullable = false)
    private Instant createdAtUtc;

    @Convert(converter = FastaSequenceConverter.class)
    @Column(name = "sequence", nullable = false, columnDefinition = "text")
    private FastaSequence sequence;

    @Column(name = "sha256_checksum", nullable = false, length = 64)
    private String sha256Checksum;

    protected GenomicSequenceJpaEntity() {
    }

    public GenomicSequenceJpaEntity(
        UUID id,
        Instant createdAtUtc,
        FastaSequence sequence,
        String sha256Checksum
    ) {
        this.id = id;
        this.createdAtUtc = createdAtUtc;
        this.sequence = sequence;
        this.sha256Checksum = sha256Checksum;
    }

    public UUID getId() {
        return id;
    }

    public Instant getCreatedAtUtc() {
        return createdAtUtc;
    }

    public FastaSequence getSequence() {
        return sequence;
    }

    public String getSha256Checksum() {
        return sha256Checksum;
    }
}
