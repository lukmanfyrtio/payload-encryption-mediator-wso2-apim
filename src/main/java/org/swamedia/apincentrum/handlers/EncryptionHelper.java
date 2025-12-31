package org.swamedia.apincentrum.handlers;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionHelper {
    private static final String ALGORITHM = "AES";
    private static final String CIPHERMODE = "AES/CBC/PKCS5Padding";
    private static final String FIXED_IV = "apicentrum202509"; // 16 chars = 16 bytes
    
    /**
     * Generates a new secret key for AES encryption and returns it as a literal string (32 characters).
     */
    public static String generateKey() {
        String CHARSET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            sb.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
        }
        return sb.toString(); // literal string 32 chars
    }

	public static void main(String[] args) {
	    // pakai fixed key dari spesifikasi
	    String key = "rzJjZuPi7aRpIiph8upXsMATMLI74U9a";
	    System.out.println("Using secret key: " + key);
	
	    String json = "{\r\n"
	            + "  \"customerName\": \"Lukman\",\r\n"
	            + "  \"delivered\": true,\r\n"
	            + "  \"address\": \"PT Swamedia Informatika\",\r\n"
	            + "  \"pizzaType\": \"string\",\r\n"
	            + "  \"creditCardNumber\": \"string\",\r\n"
	            + "  \"quantity\": 0,\r\n"
	            + "  \"orderId\": \"1\"\r\n"
	            + "}";
	
	    String encrypted = encrypt(json, key);
	    System.out.println("Encrypted: " + encrypted);
	
	    String decrypted = decrypt(encrypted, key);
	    System.out.println("Decrypted: " + decrypted);
	}

    /**
     * Encrypts a string using AES-256 CBC with PKCS5Padding and fixed IV.
     */
    public static String encrypt(String data, String key) {
        try {
            if (key.length() != 32) {
                throw new IllegalArgumentException("Key must be 32 characters (256-bit).");
            }

            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(FIXED_IV.getBytes(StandardCharsets.UTF_8));

            Cipher cipher = Cipher.getInstance(CIPHERMODE);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivSpec);

            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt data.", e);
        }
    }

    /**
     * Decrypts AES-256 CBC encrypted string using fixed IV.
     */
    public static String decrypt(String encryptedData, String key) {
        try {
            if (key.length() != 32) {
                throw new IllegalArgumentException("Key must be 32 characters (256-bit).");
            }

            SecretKeySpec secretKeySpec = new SecretKeySpec(
                    key.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(FIXED_IV.getBytes(StandardCharsets.UTF_8));

            Cipher cipher = Cipher.getInstance(CIPHERMODE);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);

            byte[] decryptedBytes = cipher.doFinal(Base64.getDecoder().decode(encryptedData));

            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Failed to decrypt data.", e);
        }
    }
}
