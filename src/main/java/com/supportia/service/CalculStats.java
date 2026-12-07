package com.supportia.service;

import com.supportia.model.Expediteur;
import com.supportia.service.StatsChatbot.QuestionFrequente;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Calculs de statistiques sans base de données ni serveur : faciles à tester. */
public final class CalculStats {

    /** Une ligne de message, dans l'ordre chronologique de chaque conversation. */
    public record LigneMessage(long conversationId, Expediteur expediteur, String contenu) { }

    private CalculStats() {}

    /** Pourcentage arrondi à une décimale ; 0 quand il n'y a rien à diviser. */
    public static double tauxPourcentage(long partie, long total) {
        if (total <= 0) {
            return 0.0;
        }
        return Math.round(partie * 1000.0 / total) / 10.0;
    }

    /** La question du client juste avant chaque message d'échec du bot. */
    public static List<String> questionsSansReponse(List<LigneMessage> lignes,
                                                    Set<String> messagesEchec) {
        Map<Long, String> derniereQuestion = new HashMap<>();
        List<String> resultat = new ArrayList<>();
        for (LigneMessage ligne : lignes) {
            if (ligne.expediteur() == Expediteur.CLIENT) {
                derniereQuestion.put(ligne.conversationId(), ligne.contenu());
            } else if (ligne.expediteur() == Expediteur.BOT
                    && messagesEchec.contains(ligne.contenu())) {
                String question = derniereQuestion.get(ligne.conversationId());
                if (question != null) {
                    resultat.add(question);
                }
            }
        }
        return resultat;
    }

    /** Regroupe les questions identiques (sans tenir compte de la casse ni des accents). */
    public static List<QuestionFrequente> regrouper(List<String> questions, int limite) {
        Map<String, String> affichage = new LinkedHashMap<>();
        Map<String, Long> compteurs = new HashMap<>();
        for (String question : questions) {
            String cle = RechercheTexte.normaliser(question).trim().replaceAll("\\s+", " ");
            affichage.putIfAbsent(cle, question.trim());
            compteurs.merge(cle, 1L, Long::sum);
        }
        List<QuestionFrequente> liste = new ArrayList<>();
        for (Map.Entry<String, Long> entree : compteurs.entrySet()) {
            liste.add(new QuestionFrequente(affichage.get(entree.getKey()), entree.getValue()));
        }
        liste.sort(Comparator.comparingLong(QuestionFrequente::getOccurrences).reversed()
                .thenComparing(QuestionFrequente::getQuestion));
        return liste.size() > limite ? new ArrayList<>(liste.subList(0, limite)) : liste;
    }
}