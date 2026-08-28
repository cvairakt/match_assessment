package com.accepted.assessment.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Persists {@link Specifier} as its betting code instead of the enum name.
 */
@Converter(autoApply = true)
public class SpecifierConverter implements AttributeConverter<Specifier, String> {

    @Override
    public String convertToDatabaseColumn(Specifier specifier) {
        return specifier == null ? null : specifier.getCode();
    }

    @Override
    public Specifier convertToEntityAttribute(String code) {
        return Specifier.fromCode(code);
    }
}