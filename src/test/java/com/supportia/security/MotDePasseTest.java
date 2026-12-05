package com.supportia.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MotDePasseTest {

    @Test
    void refuseLesMotsDePasseFaibles() {
        assertFalse(MotDePasse.estValide(null));
        assertFalse(MotDePasse.estValide("abc12"));          // trop court
        assertFalse(MotDePasse.estValide("motdepasse"));     // pas de chiffre
        assertFalse(MotDePasse.estValide("12345678"));       // pas de lettre
    }

    @Test
    void accepteUnMotDePasseCorrect() {
        assertTrue(MotDePasse.estValide("Motdepasse1"));
    }

    @Test
    void hashEtVerification() {
        String hash = MotDePasse.hasher("Motdepasse1");
        assertNotEquals("Motdepasse1", hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(MotDePasse.verifier("Motdepasse1", hash));
        assertFalse(MotDePasse.verifier("Autre1234", hash));
    }

    @Test
    void deuxHashDuMemeMotDePasseSontDifferents() {
        assertNotEquals(MotDePasse.hasher("Motdepasse1"), MotDePasse.hasher("Motdepasse1"));
    }

    @Test
    void hashInvalideNeLevePasException() {
        assertFalse(MotDePasse.verifier("Motdepasse1", "A_REMPLACER"));
    }
}