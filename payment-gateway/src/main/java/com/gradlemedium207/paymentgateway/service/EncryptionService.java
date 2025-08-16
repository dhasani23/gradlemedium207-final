package com.gradlemedium207.paymentgateway.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.core.VaultOperations;
import org.springframework.vault.support.VaultResponse;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for encrypting and decrypting sensitive payment data using HashiCorp Vault integration
 * for PCI compliance. This service handles secure operations for payment card data and other
 * sensitive information.
 * 
 * The implementation uses Vault's transit engine for encryption operations, which provides
 * a secure and compliant way to handle sensitive data without storing the actual encryption keys
 * in the application.
 */
@Service
public class EncryptionService {

    private final VaultTemplate vaultTemplate;
    
    @Value("${vault.encryption.transit-path:transit}")
    private String transitPath;
    
    @Value("${vault.encryption.key-name:payment-key}")
    private String keyName;

    /**
     * Constructor with required dependencies.
     * 
     * @param vaultTemplate Vault template for secure operations
     */
    @Autowired
    public EncryptionService(VaultTemplate vaultTemplate) {
        this.vaultTemplate = vaultTemplate;
    }

    /**
     * Encrypts sensitive data using Vault's transit engine.
     * 
     * @param data The sensitive data to encrypt
     * @return The encrypted data as a Base64-encoded string
     */
    public String encrypt(String data) {
        if (data == null || data.isEmpty()) {
            return data;
        }
        
        try {
            // Create the request body for the Vault API
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("plaintext", Base64.getEncoder().encodeToString(data.getBytes()));
            
            // Execute the encryption operation
            VaultResponse response = vaultTemplate.write(
                String.format("%s/encrypt/%s", transitPath, keyName), 
                requestBody
            );
            
            // Extract the encrypted cipher text
            if (response != null && response.getData() != null) {
                return (String) response.getData().get("ciphertext");
            } else {
                throw new RuntimeException("Failed to encrypt data: Empty response from Vault");
            }
        } catch (Exception e) {
            // Log the error without exposing sensitive details
            // FIXME: Add proper error logging
            throw new RuntimeException("Encryption operation failed", e);
        }
    }
    
    /**
     * Decrypts data that was previously encrypted by this service.
     * 
     * @param encryptedData The encrypted data (ciphertext)
     * @return The original decrypted data
     */
    public String decrypt(String encryptedData) {
        if (encryptedData == null || encryptedData.isEmpty()) {
            return encryptedData;
        }
        
        try {
            // Create the request body for the Vault API
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("ciphertext", encryptedData);
            
            // Execute the decryption operation
            VaultResponse response = vaultTemplate.write(
                String.format("%s/decrypt/%s", transitPath, keyName), 
                requestBody
            );
            
            // Extract and decode the plaintext
            if (response != null && response.getData() != null) {
                String plaintext = (String) response.getData().get("plaintext");
                return new String(Base64.getDecoder().decode(plaintext));
            } else {
                throw new RuntimeException("Failed to decrypt data: Empty response from Vault");
            }
        } catch (Exception e) {
            // Log the error without exposing sensitive details
            // FIXME: Add proper error logging
            throw new RuntimeException("Decryption operation failed", e);
        }
    }
    
    /**
     * Performs a rewrap operation for key rotation purposes.
     * This method re-encrypts data with the latest version of the encryption key.
     * 
     * @param ciphertext The data encrypted with a previous version of the key
     * @return The data encrypted with the latest version of the key
     */
    public String rewrap(String ciphertext) {
        // TODO: Implement key rotation logic with Vault's rewrap endpoint
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("ciphertext", ciphertext);
        
        VaultResponse response = vaultTemplate.write(
            String.format("%s/rewrap/%s", transitPath, keyName),
            requestBody
        );
        
        if (response != null && response.getData() != null) {
            return (String) response.getData().get("ciphertext");
        }
        
        throw new RuntimeException("Failed to rewrap encrypted data");
    }
    
    /**
     * Verifies if the Vault encryption service is properly configured and accessible.
     * This can be used for health checks and diagnostics.
     * 
     * @return true if the encryption service is operational, false otherwise
     */
    public boolean isOperational() {
        try {
            // Try a simple read operation to verify Vault connection
            vaultTemplate.opsForTransit().getKey(keyName);
            return true;
        } catch (Exception e) {
            // FIXME: Add proper error logging
            return false;
        }
    }
}