package com.quickpos.core.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Component
@Converter
public class CryptoConverter implements AttributeConverter<String, String> {

    @Autowired
    private EncryptionUtil encryptionUtil;

    @Override
    public String convertToDatabaseColumn(String attribute) {
        // Se ejecuta un milisegundo ANTES de hacer el INSERT / UPDATE
        if (attribute == null) {
            return null;
        }
        return encryptionUtil.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        // Se ejecuta un milisegundo DESPUÉS de hacer el SELECT
        if (dbData == null) {
            return null;
        }
        return encryptionUtil.decrypt(dbData);
    }
}