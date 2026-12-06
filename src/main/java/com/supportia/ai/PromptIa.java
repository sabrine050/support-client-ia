package com.supportia.ai;

import com.supportia.model.Article;
import java.util.ArrayList;
import java.util.List;

/** Construction du texte envoyé à l'IA. Aucune dépendance réseau : testable seule. */
public final class PromptIa {

    /** Réponse que l'IA doit donner quand les articles ne permettent pas de répondre. */
    public static final String AUCUNE_REPONSE = "AUCUNE_REPONSE";

    static final int EXTRAIT_MAX = 1500;

    private PromptIa() {}

    /** Consigne système : l'IA ne doit s'appuyer que sur les articles fournis. */
    public static String systeme(List<Article> extraits) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tu es l'assistant du support client. Réponds en français, de façon courte et claire, ")
                .append("en t'appuyant UNIQUEMENT sur les articles d'aide ci-dessous. ")
                .append("N'invente rien. Si les articles ne permettent pas de répondre, ")
                .append("réponds exactement : ").append(AUCUNE_REPONSE).append("\n\nARTICLES :\n");
        int numero = 1;
        for (Article article : extraits) {
            String contenu = article.getContenu();
            if (contenu.length() > EXTRAIT_MAX) {
                contenu = contenu.substring(0, EXTRAIT_MAX) + "...";
            }
            sb.append("\n[").append(numero++).append("] ").append(article.getTitre())
                    .append("\n").append(contenu).append("\n");
        }
        return sb.toString();
    }

    /** L'API exige que la conversation commence par un message "user". */
    public static List<AiMessage> historiqueValide(List<AiMessage> historique) {
        List<AiMessage> resultat = new ArrayList<>();
        for (AiMessage message : historique) {
            if (resultat.isEmpty() && !"user".equals(message.role())) {
                continue;
            }
            resultat.add(message);
        }
        return resultat;
    }

    public static boolean aucuneReponse(String texte) {
        return texte != null && texte.trim().startsWith(AUCUNE_REPONSE);
    }
}