package com.supportia.service;

import com.supportia.model.StatutConversation;

/** Règles de la note de satisfaction. Classe pure : testable sans serveur. */
public final class NotationPolicy {

    public static final int NOTE_MIN = 1;
    public static final int NOTE_MAX = 5;

    private NotationPolicy() {}

    public static boolean noteValide(Integer note) {
        return note != null && note >= NOTE_MIN && note <= NOTE_MAX;
    }

    /** On ne note qu'une conversation terminée. */
    public static boolean notationPossible(StatutConversation statut) {
        return statut == StatutConversation.CLOSE;
    }
}