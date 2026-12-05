package com.supportia.service;

/** Règle d'escalade automatique : classe pure, sans entité, testable seule. */
public final class EscaladePolicy {

    /** Nombre d'échecs consécutifs du bot qui déclenche le transfert à un agent. */
    public static final int SEUIL_ECHECS = 2;

    private EscaladePolicy() {}

    public static boolean doitEscalader(int echecsConsecutifs) {
        return echecsConsecutifs >= SEUIL_ECHECS;
    }

    /** Nouveau compteur : remis à zéro après un succès, augmenté de 1 après un échec. */
    public static int prochainCompteur(int echecsActuels, boolean succes) {
        return succes ? 0 : echecsActuels + 1;
    }
}