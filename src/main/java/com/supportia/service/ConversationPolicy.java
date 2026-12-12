package com.supportia.service;

import com.supportia.model.StatutConversation;

/** Règles de l'espace agent. Classe pure : testable sans serveur. */
public final class ConversationPolicy {

    private ConversationPolicy() {}

    /** On ne prend en charge qu'une conversation qui attend un agent. */
    public static boolean priseEnChargePossible(StatutConversation statut) {
        return statut == StatutConversation.EN_ATTENTE;
    }

    public static boolean reponseAgentPossible(StatutConversation statut) {
        return statut == StatutConversation.PRISE_EN_CHARGE;
    }

    public static boolean cloturePossible(StatutConversation statut) {
        return statut == StatutConversation.PRISE_EN_CHARGE;
    }

    /**
     * Un agent voit les conversations en attente (pour décider de les prendre)
     * et celles dont il est l'agent, quel que soit leur statut.
     */
    public static boolean agentPeutVoir(StatutConversation statut, Long agentDeLaConversation,
                                        Long acteurId) {
        if (acteurId == null) {
            return false;
        }
        return statut == StatutConversation.EN_ATTENTE || acteurId.equals(agentDeLaConversation);
    }
}