package com.lc.importador.service;

import com.lc.importador.service.EncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EncryptionServiceTest {
    
    private EncryptionService encryptionService;
    
    @BeforeEach
    void setUp() {
        encryptionService = new EncryptionService();
    }
    
    @Test
    void testEncryptDecrypt() {
        String original = "MySecretPassword123!";
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertNotNull(encrypted);
        assertNotEquals(original, encrypted);
        assertEquals(original, decrypted);
    }
    
    @Test
    void testEncryptNull() {
        String result = encryptionService.encrypt(null);
        assertNull(result);
    }
    
    @Test
    void testEncryptEmpty() {
        String result = encryptionService.encrypt("");
        assertEquals("", result);
    }
    
    @Test
    void testDecryptNull() {
        String result = encryptionService.decrypt(null);
        assertNull(result);
    }
    
    @Test
    void testDecryptEmpty() {
        String result = encryptionService.decrypt("");
        assertEquals("", result);
    }
    
    @Test
    void testMultipleEncryptions() {
        String password = "TestPassword";
        String encrypted1 = encryptionService.encrypt(password);
        String encrypted2 = encryptionService.encrypt(password);
        
        // Misma entrada debe producir misma salida cifrada
        assertEquals(encrypted1, encrypted2);
        
        // Ambas deben descifrar al mismo valor original
        assertEquals(password, encryptionService.decrypt(encrypted1));
        assertEquals(password, encryptionService.decrypt(encrypted2));
    }
    
    @Test
    void testSpecialCharacters() {
        String password = "P@ssw0rd!#$%&*()";
        String encrypted = encryptionService.encrypt(password);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertEquals(password, decrypted);
    }
    
    @Test
    void testUnicodeCharacters() {
        String password = "Contraseña中文日本語";
        String encrypted = encryptionService.encrypt(password);
        String decrypted = encryptionService.decrypt(encrypted);
        
        assertEquals(password, decrypted);
    }
}
