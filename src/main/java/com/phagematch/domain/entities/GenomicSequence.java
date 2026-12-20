package com.phagematch.domain.entities;

import com.phagematch.domain.common.BaseEntity;
import com.phagematch.domain.common.Guard;
import com.phagematch.domain.valueobjects.FastaSequence;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class GenomicSequence extends BaseEntity {

    private final FastaSequence sequence;
    private String sha256Checksum;

    public GenomicSequence(FastaSequence sequence, String sha256Checksum) {
        this.sequence = Objects.requireNonNull(sequence, "sequence must not be null.");
        this.sha256Checksum = (sha256Checksum == null || sha256Checksum.isBlank())
            ? ""
            : sha256Checksum.trim().toLowerCase(Locale.ROOT);
    }

    public GenomicSequence(FastaSequence sequence) {
        this(sequence, "");
    }

    private GenomicSequence(UUID id, Instant createdAtUtc, FastaSequence sequence, String sha256Checksum) {
        super(id, createdAtUtc);
        this.sequence = sequence;
        this.sha256Checksum = sha256Checksum;
    }

    public static GenomicSequence reconstitute(
        UUID id,
        Instant createdAtUtc,
        FastaSequence sequence,
        String sha256Checksum
    ) {
        return new GenomicSequence(id, createdAtUtc, sequence, sha256Checksum);
    }

    public FastaSequence getSequence() {
        return sequence;
    }

    public String getSha256Checksum() {
        return sha256Checksum;
    }

    public void setChecksum(String checksum) {
        this.sha256Checksum = Guard.requireNonBlank(checksum, "checksum").toLowerCase(Locale.ROOT);
    }
}
