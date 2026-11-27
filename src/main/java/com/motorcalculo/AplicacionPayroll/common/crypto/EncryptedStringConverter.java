package com.motorcalculo.AplicacionPayroll.common.crypto;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Convertidor JPA para transparentemente cifrar campos sensibles en MySQL
 * y descifrarlos al cargarlos en memoria.
 */
@Component
@Converter
public class EncryptedStringConverter implements AttributeConverter<String, String> {

    private static AesEncryptor staticEncryptor;

    @Autowired
    public void setAesEncryptor(AesEncryptor aesEncryptor) {
        EncryptedStringConverter.staticEncryptor = aesEncryptor;
    }

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }
        if (staticEncryptor == null) {
            // Fallback si se inicializa fuera del ciclo de vida de Spring
            staticEncryptor = new AesEncryptor("0123456789abcdef0123456789abcdef");
        }
        return staticEncryptor.encrypt(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        if (staticEncryptor == null) {
            staticEncryptor = new AesEncryptor("0123456789abcdef0123456789abcdef");
        }
        return staticEncryptor.decrypt(dbData);
    }
}
