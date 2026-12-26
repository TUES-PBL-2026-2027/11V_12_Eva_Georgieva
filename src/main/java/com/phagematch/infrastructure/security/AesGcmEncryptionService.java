package com.phagematch.infrastructure.security;

import com.phagematch.application.common.interfaces.EncryptionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

@Service
public class AesGcmEncryptionService implements EncryptionService {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int KEY_SIZE_BYTES = 32;
    private static final int NONCE_SIZE_BYTES = 12;
    private static final int TAG_SIZE_BITS = 128;
    private static final int TAG_SIZE_BYTES = TAG_SIZE_BITS / Byte.SIZE;

    private final SecretKey secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesGcmEncryptionService(@Value("${phagematch.security.encryption-key:}") String encodedKey) {
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new IllegalStateException("Property 'phagematch.security.encryption-key' is missing.");
        }

        byte[] decodedKey;
        try {
            decodedKey = Base64.getDecoder().decode(encodedKey.trim());
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                "Property 'phagematch.security.encryption-key' must be valid Base64.",
                ex
            );
        }

        if (decodedKey.length != KEY_SIZE_BYTES) {
            throw new IllegalStateException(
                "Property 'phagematch.security.encryption-key' must decode to " + KEY_SIZE_BYTES + " bytes."
            );
        }

        this.secretKey = new SecretKeySpec(decodedKey, "AES");
    }

    @Override
    public String encrypt(String plainText) {
        Objects.requireNonNull(plainText, "plainText must not be null.");

        byte[] nonce = new byte[NONCE_SIZE_BYTES];
        secureRandom.nextBytes(nonce);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_SIZE_BITS, nonce));
            byte[] cipherWithTag = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(NONCE_SIZE_BYTES + cipherWithTag.length);
            buffer.put(nonce);
            buffer.put(cipherWithTag);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to encrypt payload using AES-256-GCM.", ex);
        }
    }

    @Override
    public String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isBlank()) {
            throw new IllegalArgumentException("cipherText must not be blank.");
        }

        byte[] payload = Base64.getDecoder().decode(cipherText);
        if (payload.length < NONCE_SIZE_BYTES + TAG_SIZE_BYTES) {
            throw new IllegalArgumentException("Invalid encrypted payload length.");
        }

        byte[] nonce = new byte[NONCE_SIZE_BYTES];
        byte[] cipherWithTag = new byte[payload.length - NONCE_SIZE_BYTES];
        System.arraycopy(payload, 0, nonce, 0, NONCE_SIZE_BYTES);
        System.arraycopy(payload, NONCE_SIZE_BYTES, cipherWithTag, 0, cipherWithTag.length);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_SIZE_BITS, nonce));
            byte[] plainBytes = cipher.doFinal(cipherWithTag);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to decrypt payload using AES-256-GCM.", ex);
        }
    }
}
