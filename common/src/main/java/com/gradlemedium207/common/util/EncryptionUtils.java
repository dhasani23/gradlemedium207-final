package com.gradlemedium207.common.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;

/**
 * Utility class for encryption and hashing operations including password hashing,
 * data encryption, and secure random generation.
 * 
 * @since 1.0
 */
public class EncryptionUtils {

    private static final String BCRYPT_PREFIX = "$2a$10$";
    private static final int BCRYPT_COST = 10;
    private static final int SALT_LENGTH = 16;
    private static final String AES_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String SECRET_KEY_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int AES_KEY_LENGTH = 256;
    private static final int ITERATION_COUNT = 65536;
    private static final String SECURE_RANDOM_ALGORITHM = "SHA1PRNG";
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_=+";
    
    private EncryptionUtils() {
        // Private constructor to prevent instantiation
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
    
    /**
     * Hashes a password using BCrypt algorithm.
     * 
     * @param password The plain text password to hash
     * @return The BCrypt hashed password
     */
    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        try {
            // Generate a salt for this specific password
            String salt = generateSalt();
            
            // In a real implementation, we would use a BCrypt library
            // For demonstration purposes, we're simulating BCrypt with PBKDF2
            SecretKeyFactory skf = SecretKeyFactory.getInstance(SECRET_KEY_ALGORITHM);
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATION_COUNT, AES_KEY_LENGTH);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            
            // Encode the hash and combine with salt for storage
            String hashedPassword = BCRYPT_PREFIX + Base64.getEncoder().encodeToString(hash);
            
            // TODO: Replace with actual BCrypt implementation using a library like jBCrypt
            return hashedPassword;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
    
    /**
     * Verifies a password against its hash.
     * 
     * @param password The plain text password to verify
     * @param hashedPassword The BCrypt hashed password to verify against
     * @return True if the password matches the hash, false otherwise
     */
    public static boolean verifyPassword(String password, String hashedPassword) {
        if (password == null || password.isEmpty() || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        
        // FIXME: This is a simplified verification that doesn't use actual BCrypt
        // In a real implementation, use BCrypt's checkpw method
        try {
            // Extract the salt from the stored hash
            String salt = hashedPassword.substring(BCRYPT_PREFIX.length(), BCRYPT_PREFIX.length() + 24);
            
            // Hash the provided password with the same salt
            SecretKeyFactory skf = SecretKeyFactory.getInstance(SECRET_KEY_ALGORITHM);
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            KeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATION_COUNT, AES_KEY_LENGTH);
            byte[] hash = skf.generateSecret(spec).getEncoded();
            String newHashedPassword = BCRYPT_PREFIX + Base64.getEncoder().encodeToString(hash);
            
            // Compare the calculated hash with the stored hash
            return hashedPassword.equals(newHashedPassword);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Generates a random salt for password hashing.
     * 
     * @return Base64 encoded salt string
     */
    public static String generateSalt() {
        SecureRandom random;
        try {
            random = SecureRandom.getInstance(SECURE_RANDOM_ALGORITHM);
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            return Base64.getEncoder().encodeToString(salt);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating salt", e);
        }
    }
    
    /**
     * Encrypts data using AES encryption.
     * 
     * @param data The plain text data to encrypt
     * @param key The encryption key
     * @return Base64 encoded encrypted string
     */
    public static String encrypt(String data, String key) {
        if (data == null || key == null) {
            throw new IllegalArgumentException("Data and key cannot be null");
        }
        
        try {
            // Generate a salt for key derivation
            byte[] salt = new byte[SALT_LENGTH];
            SecureRandom random = SecureRandom.getInstance(SECURE_RANDOM_ALGORITHM);
            random.nextBytes(salt);
            
            // Derive encryption key from the provided key
            SecretKey secretKey = deriveKey(key, salt);
            
            // Generate initialization vector
            byte[] iv = new byte[16];
            random.nextBytes(iv);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            
            // Initialize cipher for encryption
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
            
            // Encrypt the data
            byte[] encrypted = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            
            // Combine salt, IV, and encrypted data
            byte[] combined = new byte[salt.length + iv.length + encrypted.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(iv, 0, combined, salt.length, iv.length);
            System.arraycopy(encrypted, 0, combined, salt.length + iv.length, encrypted.length);
            
            // Return Base64 encoded result
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting data", e);
        }
    }
    
    /**
     * Decrypts data using AES decryption.
     * 
     * @param encryptedData The Base64 encoded encrypted data
     * @param key The decryption key
     * @return Decrypted string
     */
    public static String decrypt(String encryptedData, String key) {
        if (encryptedData == null || key == null) {
            throw new IllegalArgumentException("Encrypted data and key cannot be null");
        }
        
        try {
            // Decode from Base64
            byte[] combined = Base64.getDecoder().decode(encryptedData);
            
            // Extract salt, IV, and encrypted data
            byte[] salt = Arrays.copyOfRange(combined, 0, SALT_LENGTH);
            byte[] iv = Arrays.copyOfRange(combined, SALT_LENGTH, SALT_LENGTH + 16);
            byte[] encrypted = Arrays.copyOfRange(combined, SALT_LENGTH + 16, combined.length);
            
            // Derive key using the same salt
            SecretKey secretKey = deriveKey(key, salt);
            
            // Initialize cipher for decryption
            Cipher cipher = Cipher.getInstance(AES_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));
            
            // Decrypt the data
            byte[] decrypted = cipher.doFinal(encrypted);
            
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting data", e);
        }
    }
    
    /**
     * Helper method to derive a secret key from a password and salt.
     */
    private static SecretKey deriveKey(String password, byte[] salt) throws NoSuchAlgorithmException, InvalidKeySpecException {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(SECRET_KEY_ALGORITHM);
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATION_COUNT, AES_KEY_LENGTH);
        SecretKey tmp = factory.generateSecret(spec);
        return new SecretKeySpec(tmp.getEncoded(), "AES");
    }
    
    /**
     * Generates a cryptographically secure random string.
     * 
     * @param length The length of the random string
     * @return A random string with the specified length
     */
    public static String generateSecureRandom(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than zero");
        }
        
        try {
            SecureRandom random = SecureRandom.getInstance(SECURE_RANDOM_ALGORITHM);
            StringBuilder sb = new StringBuilder(length);
            
            for (int i = 0; i < length; i++) {
                int randomIndex = random.nextInt(CHARACTERS.length());
                sb.append(CHARACTERS.charAt(randomIndex));
            }
            
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating secure random string", e);
        }
    }
    
    /**
     * Generates MD5 hash of the input data.
     * 
     * WARNING: MD5 is not cryptographically secure and should not be used
     * for sensitive information. Use SHA-256 or better for secure hashing.
     * 
     * @param data The data to hash
     * @return MD5 hash as a hexadecimal string
     */
    public static String md5Hash(String data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating MD5 hash", e);
        }
    }
    
    /**
     * Generates SHA-256 hash of the input data.
     * 
     * @param data The data to hash
     * @return SHA-256 hash as a hexadecimal string
     */
    public static String sha256Hash(String data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating SHA-256 hash", e);
        }
    }
    
    /**
     * Helper method to convert byte array to hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}