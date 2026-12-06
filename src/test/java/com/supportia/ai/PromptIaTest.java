package com.supportia.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.supportia.model.Article;
import java.util.List;
import org.junit.jupiter.api.Test;

class PromptIaTest {

    private Article article(String titre, String contenu) {
        Article a = new Article();
        a.setTitre(titre);
        a.setContenu(contenu);
        return a;
    }

    @Test
    void leSystemeContientLesArticlesEtLaConsigne() {
        String texte = PromptIa.systeme(List.of(
                article("Suivre sa livraison", "Allez dans Mes commandes."),
                article("Retours", "Vous avez 14 jours.")));
        assertTrue(texte.contains("Suivre sa livraison"));
        assertTrue(texte.contains("Vous avez 14 jours."));
        assertTrue(texte.contains(PromptIa.AUCUNE_REPONSE));
    }

    @Test
    void unContenuTresLongEstTronque() {
        String texte = PromptIa.systeme(List.of(article("Long", "x".repeat(5000))));
        assertTrue(texte.length() < 2500);
    }

    @Test
    void l_historiqueCommenceParUnMessageUser() {
        List<AiMessage> resultat = PromptIa.historiqueValide(List.of(
                new AiMessage("assistant", "a"),
                new AiMessage("user", "b"),
                new AiMessage("assistant", "c")));
        assertEquals(2, resultat.size());
        assertEquals("user", resultat.get(0).role());
    }

    @Test
    void reconnaitLaReponseAucuneReponse() {
        assertTrue(PromptIa.aucuneReponse("AUCUNE_REPONSE"));
        assertTrue(PromptIa.aucuneReponse("  AUCUNE_REPONSE.  "));
        assertFalse(PromptIa.aucuneReponse("Voici la réponse."));
        assertFalse(PromptIa.aucuneReponse(null));
    }
}