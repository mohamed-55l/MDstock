package com.gestionmedicale.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitaires de validation des formulaires et de hashage des mots de passe.
 */
public class ValidationUtils {

    private ValidationUtils() {}

    /** Hash SHA-256 d'une chaîne */
    public static String hashSHA256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 non disponible", e);
        }
    }

    /** Vérifie qu'une chaîne n'est pas vide */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Valide une adresse email basique */
    public static boolean isEmailValide(String email) {
        if (isBlank(email)) return false;
        return email.matches("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");
    }

    /** Vérifie qu'une chaîne représente un entier positif */
    public static boolean isEntierPositif(String s) {
        try {
            return Integer.parseInt(s.trim()) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Vérifie qu'une chaîne représente un double positif */
    public static boolean isDoublePositif(String s) {
        try {
            return Double.parseDouble(s.trim().replace(",", ".")) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Parse un double depuis une chaîne (accepte virgule ou point) */
    public static double parseDouble(String s) {
        if (isBlank(s)) return 0.0;
        try {
            return Double.parseDouble(s.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /** Parse un entier depuis une chaîne */
    public static int parseInt(String s) {
        if (isBlank(s)) return 0;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Valide un numéro de téléphone marocain ou international */
    public static boolean isTelephoneValide(String tel) {
        if (isBlank(tel)) return true; // optionnel
        return tel.replaceAll("[\\s\\-+()]", "").matches("\\d{8,15}");
    }

    /** Vérifie qu'une référence ne contient que des caractères autorisés */
    public static boolean isReferenceValide(String ref) {
        if (isBlank(ref)) return false;
        return ref.matches("[A-Za-z0-9\\-_/]+");
    }
}
