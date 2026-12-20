package com.phagematch.domain;

import com.phagematch.domain.valueobjects.FastaSequence;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FastaSequenceTest {

    @Test
    void shouldStripHeadersAndBlankLinesAndNormalizeNucleotides() {
        String raw = """
            >NC_001416 Enterobacteria phage lambda

            atcg
            GGnnTT
            """;

        FastaSequence sequence = new FastaSequence(raw);

        assertEquals(raw, sequence.getRawValue());
        assertEquals("ATCGGGNNTT", sequence.getValue());
        assertEquals(10, sequence.getLength());
    }

    @Test
    void shouldThrowWhenSequenceIsBlank() {
        assertThrows(IllegalArgumentException.class, () -> new FastaSequence("   "));
    }

    @Test
    void shouldThrowWhenOnlyHeaderIsProvided() {
        assertThrows(IllegalArgumentException.class, () -> new FastaSequence(">phage_header_only"));
    }

    @Test
    void shouldThrowWhenInvalidNucleotideIsPresent() {
        assertThrows(IllegalArgumentException.class, () -> new FastaSequence(">header\nATCGX"));
    }
}
