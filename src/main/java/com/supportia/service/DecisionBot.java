package com.supportia.service;

import com.supportia.model.StatutConversation;

/** Décide ce que fait le bot après une tentative de réponse. Aucune base de données ici. */
public final class DecisionBot {

    public enum Action {
        IGNORER,                 // le bot se tait (conversation déjà transférée ou close)
        REPONDRE,                // réponse réussie : on l'enregistre avec ses sources
        DEMANDER_REFORMULATION,  // 1er échec : "je n'ai pas trouvé, reformulez ou parlez à un agent"
        ESCALADER                // 2e échec consécutif : la conversation passe à EN_ATTENTE
    }

    public record Decision(Action action, int echecsConsecutifs) {}

    private DecisionBot() {}

    /** Le bot ne parle que tant que la conversation est au statut BOT. */
    public static boolean botActif(StatutConversation statut) {
        return statut == StatutConversation.BOT;
    }
    /** Le transfert manuel vers un agent n'est possible que tant que le statut est BOT. */
    public static boolean transfertManuelPossible(StatutConversation statut) {
        return statut == StatutConversation.BOT;
    }

    /**
     * @param reponseObtenue true si des articles ont été trouvés ET que l'IA a répondu ;
     *                       false si aucun article ou si l'API est en panne
     */
    public static Decision apresTentative(StatutConversation statut, int echecsActuels,
                                          boolean reponseObtenue) {
        if (!botActif(statut)) {
            return new Decision(Action.IGNORER, echecsActuels);
        }
        int nouveauCompteur = EscaladePolicy.prochainCompteur(echecsActuels, reponseObtenue);
        if (reponseObtenue) {
            return new Decision(Action.REPONDRE, nouveauCompteur);
        }
        return EscaladePolicy.doitEscalader(nouveauCompteur)
                ? new Decision(Action.ESCALADER, nouveauCompteur)
                : new Decision(Action.DEMANDER_REFORMULATION, nouveauCompteur);
    }
}