package com.lc.importador.service;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

/**
 * Servicio de cifrado para proteger credenciales
 */
public class EncryptionService {
    private static final Logger logger = LoggerFactory.getLogger(EncryptionService.class);
    private static final String ALGORITHM = "AES";
    private static final String DEFAULT_KEY = "ImportadorDB2024Key"; // En producción, usar una clave más segura
    
    private SecretKeySpec secretKey;
    
    public EncryptionService() {
        this(DEFAULT_KEY);
    }
    
    public EncryptionService(String key) {
        setKey(key);
    }
    
    /**
     * Establece la clave de cifrado
     */
    private void setKey(String myKey) {
        try {
            byte[] key = myKey.getBytes(StandardCharsets.UTF_8);
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); // Use only first 128 bit
            secretKey = new SecretKeySpec(key, ALGORITHM);
        } catch (Exception e) {
            logger.error("Error al establecer clave de cifrado", e);
        }
    }
    
    /**
     * Cifra una cadena
     */
    public String encrypt(String strToEncrypt) {
        if (strToEncrypt == null || strToEncrypt.isEmpty()) {
            return strToEncrypt;
        }
        
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            return Base64.encodeBase64String(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            logger.error("Error al cifrar", e);
            return null;
        }
    }
    
    /**
     * Descifra una cadena
     */
    public String decrypt(String strToDecrypt) {
        if (strToDecrypt == null || strToDecrypt.isEmpty()) {
            return strToDecrypt;
        }
        
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            return new String(cipher.doFinal(Base64.decodeBase64(strToDecrypt)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("Error al descifrar", e);
            return null;
        }
    }
    
    /**
     * Valida si una cadena está cifrada
     */
    public boolean isEncrypted(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        
        try {
            Base64.decodeBase64(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
