package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.supportia.model.StatutConversation;
import org.junit.jupiter.api.Test;

class NotationPolicyTest {

    @Test
    void accepteLesNotesDe1A5() {
        for (int note = 1; note <= 5; note++) {
            assertTrue(NotationPolicy.noteValide(note));
        }
    }

    @Test
    void refuseLesNotesHorsLimites() {
        assertFalse(NotationPolicy.noteValide(0));
        assertFalse(NotationPolicy.noteValide(6));
        assertFalse(NotationPolicy.noteValide(-1));
        assertFalse(NotationPolicy.noteValide(null));
    }

    @Test
    void notationSeulementApresCloture() {
        assertTrue(NotationPolicy.notationPossible(StatutConversation.CLOSE));
        assertFalse(NotationPolicy.notationPossible(StatutConversation.BOT));
        assertFalse(NotationPolicy.notationPossible(StatutConversation.EN_ATTENTE));
        assertFalse(NotationPolicy.notationPossible(StatutConversation.PRISE_EN_CHARGE));
    }
}