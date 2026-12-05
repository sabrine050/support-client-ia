package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EscaladePolicyTest {

    @Test
    void pasDEscaladeAvecZeroOuUnEchec() {
        assertFalse(EscaladePolicy.doitEscalader(0));
        assertFalse(EscaladePolicy.doitEscalader(1));
    }

    @Test
    void escaladeAuSeuilEtAuDela() {
        assertTrue(EscaladePolicy.doitEscalader(2));
        assertTrue(EscaladePolicy.doitEscalader(3));
    }

    @Test
    void echecAugmenteLeCompteur() {
        assertEquals(1, EscaladePolicy.prochainCompteur(0, false));
        assertEquals(2, EscaladePolicy.prochainCompteur(1, false));
    }

    @Test
    void succesRemetLeCompteurAZero() {
        assertEquals(0, EscaladePolicy.prochainCompteur(1, true));
        assertEquals(0, EscaladePolicy.prochainCompteur(0, true));
    }
}