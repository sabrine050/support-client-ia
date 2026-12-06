package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.supportia.model.StatutConversation;
import com.supportia.service.DecisionBot.Action;
import com.supportia.service.DecisionBot.Decision;
import org.junit.jupiter.api.Test;

class DecisionBotTest {

    @Test
    void leBotNeParleQueAuStatutBot() {
        assertTrue(DecisionBot.botActif(StatutConversation.BOT));
        assertFalse(DecisionBot.botActif(StatutConversation.EN_ATTENTE));
        assertFalse(DecisionBot.botActif(StatutConversation.PRISE_EN_CHARGE));
        assertFalse(DecisionBot.botActif(StatutConversation.CLOSE));
    }

    @Test
    void leBotSeTaitSiLeStatutNEstPasBot() {
        for (StatutConversation statut : StatutConversation.values()) {
            if (statut == StatutConversation.BOT) {
                continue;
            }
            Decision d = DecisionBot.apresTentative(statut, 1, true);
            assertEquals(Action.IGNORER, d.action());
            assertEquals(1, d.echecsConsecutifs()); // compteur inchangé
        }
    }

    @Test
    void reponseReussieRemetLeCompteurAZero() {
        Decision d = DecisionBot.apresTentative(StatutConversation.BOT, 1, true);
        assertEquals(Action.REPONDRE, d.action());
        assertEquals(0, d.echecsConsecutifs());
    }

    @Test
    void premierEchecDemandeUneReformulation() {
        Decision d = DecisionBot.apresTentative(StatutConversation.BOT, 0, false);
        assertEquals(Action.DEMANDER_REFORMULATION, d.action());
        assertEquals(1, d.echecsConsecutifs());
    }

    @Test
    void deuxiemeEchecConsecutifEscalade() {
        Decision d = DecisionBot.apresTentative(StatutConversation.BOT, 1, false);
        assertEquals(Action.ESCALADER, d.action());
        assertEquals(2, d.echecsConsecutifs());
    }

    @Test
    void unSuccesEntreDeuxEchecsEvitelEscalade() {
        Decision d1 = DecisionBot.apresTentative(StatutConversation.BOT, 0, false);
        Decision d2 = DecisionBot.apresTentative(StatutConversation.BOT, d1.echecsConsecutifs(), true);
        Decision d3 = DecisionBot.apresTentative(StatutConversation.BOT, d2.echecsConsecutifs(), false);
        assertEquals(Action.DEMANDER_REFORMULATION, d3.action());
        assertEquals(1, d3.echecsConsecutifs());
    }
    @Test
    void transfertManuelSeulementAuStatutBot() {
        assertTrue(DecisionBot.transfertManuelPossible(StatutConversation.BOT));
        assertFalse(DecisionBot.transfertManuelPossible(StatutConversation.EN_ATTENTE));
        assertFalse(DecisionBot.transfertManuelPossible(StatutConversation.PRISE_EN_CHARGE));
        assertFalse(DecisionBot.transfertManuelPossible(StatutConversation.CLOSE));
    }
}