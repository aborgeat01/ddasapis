package com.motorcalculo.AplicacionPayroll.common.crypto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AesEncryptorTest {

    private AesEncryptor encryptor;

    @BeforeEach
    void setUp() {
        encryptor = new AesEncryptor("miClaveSecretaSuperSegura2026!#");
    }

    @Test
    @DisplayName("Debe cifrar y descifrar una cadena sensible correctamente manteniendo su valor original")
    void testEncryptAndDecryptSuccess() {
        String originalSecret = "geoVictoria_api_key_secret_99887766";

        String encrypted = encryptor.encrypt(originalSecret);

        assertNotNull(encrypted);
        assertNotEquals(originalSecret, encrypted);

        String decrypted = encryptor.decrypt(encrypted);

        assertEquals(originalSecret, decrypted);
    }

    @Test
    @DisplayName("Dos cifrados del mismo texto deben producir diferentes ciphertexts por el IV aleatorio")
    void testIvRandomness() {
        String secret = "same_secret_token";

        String encrypted1 = encryptor.encrypt(secret);
        String encrypted2 = encryptor.encrypt(secret);

        assertNotEquals(encrypted1, encrypted2, "AES-GCM con IV aleatorio debe producir ciphertexts diferentes");
        assertEquals(secret, encryptor.decrypt(encrypted1));
        assertEquals(secret, encryptor.decrypt(encrypted2));
    }

    @Test
    @DisplayName("Manejo de nulos y cadenas vacías")
    void testNullAndEmptyHandling() {
        assertNull(encryptor.encrypt(null));
        assertNull(encryptor.decrypt(null));
        assertEquals("", encryptor.encrypt(""));
        assertEquals("", encryptor.decrypt(""));
    }
}
