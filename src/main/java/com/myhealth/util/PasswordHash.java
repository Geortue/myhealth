package com.myhealth.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for hashing passwords using SHA-256.
 * Passwords are never stored in plaintext.
 */
public class PasswordHash {

    /**
     * Hashes a plaintext password using SHA-256.
     *
     * @param password the plaintext password
     * @return the hex-encoded SHA-256 hash
     */
    public static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes());

            // Convert bytes to hex string
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found.", e);
        }
    }

    /**
     * Checks whether a plaintext password matches a stored hash.
     *
     * @param plaintext  the password the user typed
     * @param storedHash the hash stored in the database
     * @return true if they match
     */
    public static boolean verify(String plaintext, String storedHash) {
        return hash(plaintext).equals(storedHash);
    }
}