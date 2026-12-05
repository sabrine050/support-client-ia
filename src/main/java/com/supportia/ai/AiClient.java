package com.supportia.ai;

import com.supportia.model.Article;
import java.util.List;

public interface AiClient {

    /**
     * Répond à la question en s'appuyant uniquement sur les extraits d'articles fournis.
     * @throws AiException si l'IA est indisponible ou renvoie une réponse inutilisable
     */
    String repondre(String question, List<Article> extraits, List<AiMessage> historique)
            throws AiException;
}