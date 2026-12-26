package com.phagematch.application.common.interfaces;

public interface EncryptionService {

    String encrypt(String plainText);

    String decrypt(String cipherText);
}
