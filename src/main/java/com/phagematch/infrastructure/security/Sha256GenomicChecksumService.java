package com.phagematch.infrastructure.security;

import com.phagematch.application.common.interfaces.GenomicChecksumService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

@Service
public class Sha256GenomicChecksumService implements GenomicChecksumService {

    private static final HexFormat HEX_FORMAT = HexFormat.of();

    @Override
    public String computeSha256(String fastaContent) {
        Objects.requireNonNull(fastaContent, "fastaContent must not be null.");

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(fastaContent.getBytes(StandardCharsets.UTF_8));
            return HEX_FORMAT.formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable.", ex);
        }
    }

    @Override
    public boolean verifySha256(String fastaContent, String expectedChecksum) {
        Objects.requireNonNull(fastaContent, "fastaContent must not be null.");

        if (expectedChecksum == null || expectedChecksum.isBlank()) {
            return false;
        }

        String actualHex = computeSha256(fastaContent);
        String normalizedExpected = expectedChecksum.trim().toLowerCase(Locale.ROOT);

        return MessageDigest.isEqual(
            actualHex.getBytes(StandardCharsets.UTF_8),
            normalizedExpected.getBytes(StandardCharsets.UTF_8)
        );
    }
}
