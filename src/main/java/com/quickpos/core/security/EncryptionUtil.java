package com.quickpos.core.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

@Component
public class EncryptionUtil {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int TAG_LENGTH_BIT = 128; // 16 bytes de etiqueta de autenticidad
    private static final int IV_LENGTH_BYTE = 12;  // 12 bytes para el vector de inicialización

    // Spring inyectará el valor desde tu application.yml
    @Value("${app.security.encryption-key}")
    private String masterKey;

    public String encrypt(String plainText) {
        if (plainText == null) return null;

        try {
            // 1. Generar un IV aleatorio para cada cifrado (Vital para la seguridad)
            byte[] iv = new byte[IV_LENGTH_BYTE];
            new SecureRandom().nextBytes(iv);

            // 2. Preparar la llave maestra y el cifrador
            // 2. Preparar la llave maestra y el cifrador
            SecretKeySpec keySpec = new SecretKeySpec(masterKey.trim().getBytes(StandardCharsets.UTF_8), "AES");
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmParameterSpec);

            // 3. Cifrar el texto
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // 4. Empaquetar el IV y el texto cifrado juntos (necesitaremos el IV para descifrar)
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + cipherText.length);
            byteBuffer.put(iv);
            byteBuffer.put(cipherText);

            // 5. Devolverlo como un String en Base64 para guardarlo en la base de datos
            return Base64.getEncoder().encodeToString(byteBuffer.array());

        } catch (Exception e) {
            throw new RuntimeException("Error al encriptar los datos", e);
        }
    }

    public String decrypt(String encryptedBase64) {
        if (encryptedBase64 == null) return null;

        try {
            // 1. Decodificar el Base64
            byte[] cipherMessage = Base64.getDecoder().decode(encryptedBase64);

            // 2. Extraer el IV (los primeros 12 bytes) y el texto cifrado (el resto)
            ByteBuffer byteBuffer = ByteBuffer.wrap(cipherMessage);
            byte[] iv = new byte[IV_LENGTH_BYTE];
            byteBuffer.get(iv);
            byte[] cipherText = new byte[byteBuffer.remaining()];
            byteBuffer.get(cipherText);

            // 3. Preparar el descifrador
            SecretKeySpec keySpec = new SecretKeySpec(masterKey.getBytes(StandardCharsets.UTF_8), "AES");
            GCMParameterSpec gcmParameterSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmParameterSpec);

            // 4. Descifrar y devolver el texto original
            byte[] plainText = cipher.doFinal(cipherText);
            return new String(plainText, StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException("Error al desencriptar los datos. ¿Cambió la llave maestra?", e);
        }
    }
}