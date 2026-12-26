package com.phagematch.application.common.interfaces;

public interface GenomicChecksumService {

    String computeSha256(String fastaContent);

    boolean verifySha256(String fastaContent, String expectedChecksum);
}
