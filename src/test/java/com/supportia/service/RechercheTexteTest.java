package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RechercheTexteTest {

    @Test
    void normaliseLesAccentsEtLaCasse() {
        assertEquals("reclamation", RechercheTexte.normaliser("Réclamation"));
    }

    @Test
    void extraitLesMotsUtilesSansLesMotsVides() {
        assertEquals(List.of("suivre", "livraison"),
                RechercheTexte.extraireTermes("Comment suivre ma livraison ?"));
    }

    @Test
    void ignoreLesDoublonsEtLesMotsCourts() {
        assertEquals(List.of("colis"), RechercheTexte.extraireTermes("Mon colis, le colis !"));
    }

    @Test
    void uneQuestionVideNeDonneAucunTerme() {
        assertTrue(RechercheTexte.extraireTermes("   ").isEmpty());
    }
}