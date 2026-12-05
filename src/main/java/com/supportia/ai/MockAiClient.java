package com.supportia.ai;

import com.supportia.model.Article;
import java.util.List;

/** Faux client IA : construit une réponse à partir du premier extrait, sans réseau. */
public class MockAiClient implements AiClient {

    private static final int LONGUEUR_MAX = 300;

    @Override
    public String repondre(String question, List<Article> extraits, List<AiMessage> historique)
            throws AiException {
        if (extraits == null || extraits.isEmpty()) {
            throw new AiException("Aucun extrait fourni.");
        }
        Article premier = extraits.get(0);
        String contenu = premier.getContenu();
        if (contenu.length() > LONGUEUR_MAX) {
            contenu = contenu.substring(0, LONGUEUR_MAX).trim() + "...";
        }
        return "(Réponse simulée) D'après l'article « " + premier.getTitre() + " » : " + contenu;
    }
}