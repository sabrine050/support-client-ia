package com.supportia.security;

import org.mindrot.jbcrypt.BCrypt;

/** Règles et hachage des mots de passe. Classe pure : testable sans serveur. */
public final class MotDePasse {

    public static final String REGLE =
            "Le mot de passe doit contenir 8 à 72 caractères, avec au moins une lettre et un chiffre.";

    private MotDePasse() {}

    public static boolean estValide(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8 || motDePasse.length() > 72) {
            return false;
        }
        boolean lettre = false;
        boolean chiffre = false;
        for (char c : motDePasse.toCharArray()) {
            if (Character.isLetter(c)) {
                lettre = true;
            } else if (Character.isDigit(c)) {
                chiffre = true;
            }
        }
        return lettre && chiffre;
    }

    public static String hasher(String clair) {
        return BCrypt.hashpw(clair, BCrypt.gensalt(10));
    }

    public static boolean verifier(String clair, String hash) {
        try {
            return BCrypt.checkpw(clair, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash mal formé
        }
    }
}