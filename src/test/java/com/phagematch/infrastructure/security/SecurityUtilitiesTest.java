package com.phagematch.infrastructure.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityUtilitiesTest {

    private static final String TEST_KEY = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void shouldEncryptAndDecryptWithRandomNonces() {
        AesGcmEncryptionService service = new AesGcmEncryptionService(TEST_KEY);
        String plainText = "BG-PATIENT-99812";

        String cipherOne = service.encrypt(plainText);
        String cipherTwo = service.encrypt(plainText);

        assertNotEquals(plainText, cipherOne);
        assertNotEquals(cipherOne, cipherTwo);
        assertEquals(plainText, service.decrypt(cipherOne));
        assertEquals(plainText, service.decrypt(cipherTwo));
    }

    @Test
    void shouldRejectInvalidKeySize() {
        String shortKey = Base64.getEncoder().encodeToString(new byte[16]);

        assertThrows(IllegalStateException.class, () -> new AesGcmEncryptionService(shortKey));
    }

    @Test
    void shouldComputeAndVerifySha256Checksum() {
        Sha256GenomicChecksumService service = new Sha256GenomicChecksumService();
        String fasta = ">phage\nATCGGGNNTT";

        String checksum = service.computeSha256(fasta);

        assertEquals(64, checksum.length());
        assertEquals(checksum.toLowerCase(), checksum);
        assertTrue(service.verifySha256(fasta, checksum.toUpperCase()));
        assertFalse(service.verifySha256(fasta, "0".repeat(64)));
    }
}
