package com.eventmanager.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitaire de hachage des mots de passe en SHA-256 (Section 4.1 du Cahier des Charges).
 */
public class PasswordUtils {

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur de hachage SHA-256", e);
        }
    }

    /**
     * Vérifie si le mot de passe brut correspond au hash stocké ou au texte brut de test.
     */
    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) return false;
        // Compatible mot de passe brut (données de test initiales) ou hashé en SHA-256
        if (plainPassword.equals(storedPassword)) return true;
        return hashPassword(plainPassword).equalsIgnoreCase(storedPassword);
    }
}
