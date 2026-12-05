package com.supportia.service;

import com.supportia.model.Article;
import com.supportia.model.MotCle;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Outils de texte purs (sans serveur) : faciles à tester. */
public final class RechercheTexte {

    private static final Set<String> MOTS_VIDES = Set.of(
            "les", "des", "une", "que", "qui", "quoi", "dans", "mon", "mes", "ton", "tes",
            "puis", "peut", "peux", "avec", "sur", "pas", "vous", "nous", "comment", "pour",
            "quand", "quel", "quelle", "quels", "quelles", "cette", "ces", "mais", "aussi",
            "donc", "car", "ont", "sont", "fait", "faire", "plus", "moi", "votre", "vos",
            "notre", "nos", "leur", "elle", "elles", "ils", "tout", "tous", "etre", "avoir",
            "est", "suis", "bonjour", "merci");

    private RechercheTexte() { }

    /** Minuscules et sans accents : "Réclamation" donne "reclamation". */
    public static String normaliser(String texte) {
        if (texte == null) {
            return "";
        }
        String bas = texte.toLowerCase(Locale.ROOT);
        return Normalizer.normalize(bas, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** Mots utiles d'une question : sans accents, sans doublons, sans mots vides. */
    public static List<String> extraireTermes(String question) {
        Set<String> termes = new LinkedHashSet<>();
        for (String mot : normaliser(question).split("[^a-z0-9]+")) {
            if (mot.length() >= 3 && !MOTS_VIDES.contains(mot)) {
                termes.add(mot);
            }
        }
        return new ArrayList<>(termes);
    }

    /** Pertinence d'un article : titre et mots-clés comptent plus que le contenu. */
    public static int score(Article article, List<String> termes) {
        String titre = normaliser(article.getTitre());
        String contenu = normaliser(article.getContenu());
        int score = 0;
        for (String terme : termes) {
            if (titre.contains(terme)) {
                score += 3;
            }
            if (contenu.contains(terme)) {
                score += 1;
            }
            for (MotCle motCle : article.getMotsCles()) {
                if (normaliser(motCle.getLibelle()).contains(terme)) {
                    score += 3;
                    break;
                }
            }
        }
        return score;
    }
}