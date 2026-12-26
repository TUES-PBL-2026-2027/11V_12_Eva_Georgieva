package com.phagematch.infrastructure.persistence.converters;

import com.phagematch.domain.valueobjects.FastaSequence;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class FastaSequenceConverter implements AttributeConverter<FastaSequence, String> {

    @Override
    public String convertToDatabaseColumn(FastaSequence attribute) {
        return attribute == null ? null : attribute.getRawValue();
    }

    @Override
    public FastaSequence convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new FastaSequence(dbData);
    }
}
