package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.supportia.model.StatutConversation;
import org.junit.jupiter.api.Test;

class ConversationPolicyTest {

    @Test
    void priseEnChargeSeulementEnAttente() {
        assertTrue(ConversationPolicy.priseEnChargePossible(StatutConversation.EN_ATTENTE));
        assertFalse(ConversationPolicy.priseEnChargePossible(StatutConversation.BOT));
        assertFalse(ConversationPolicy.priseEnChargePossible(StatutConversation.PRISE_EN_CHARGE));
        assertFalse(ConversationPolicy.priseEnChargePossible(StatutConversation.CLOSE));
    }

    @Test
    void reponseEtClotureSeulementPriseEnCharge() {
        assertTrue(ConversationPolicy.reponseAgentPossible(StatutConversation.PRISE_EN_CHARGE));
        assertTrue(ConversationPolicy.cloturePossible(StatutConversation.PRISE_EN_CHARGE));
        for (StatutConversation statut : StatutConversation.values()) {
            if (statut != StatutConversation.PRISE_EN_CHARGE) {
                assertFalse(ConversationPolicy.reponseAgentPossible(statut));
                assertFalse(ConversationPolicy.cloturePossible(statut));
            }
        }
    }

    @Test
    void toutAgentVoitLesConversationsEnAttente() {
        assertTrue(ConversationPolicy.agentPeutVoir(StatutConversation.EN_ATTENTE, null, 7L));
        assertTrue(ConversationPolicy.agentPeutVoir(StatutConversation.EN_ATTENTE, 3L, 7L));
    }

    @Test
    void unAgentNeVoitQueSesConversationsEnCoursOuTerminees() {
        assertTrue(ConversationPolicy.agentPeutVoir(StatutConversation.PRISE_EN_CHARGE, 7L, 7L));
        assertTrue(ConversationPolicy.agentPeutVoir(StatutConversation.CLOSE, 7L, 7L));
        assertFalse(ConversationPolicy.agentPeutVoir(StatutConversation.PRISE_EN_CHARGE, 3L, 7L));
        assertFalse(ConversationPolicy.agentPeutVoir(StatutConversation.BOT, null, 7L));
        assertFalse(ConversationPolicy.agentPeutVoir(StatutConversation.EN_ATTENTE, null, null));
    }
}