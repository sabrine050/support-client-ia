package com.supportia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.supportia.model.Expediteur;
import com.supportia.service.CalculStats.LigneMessage;
import com.supportia.service.StatsChatbot.QuestionFrequente;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CalculStatsTest {

    @Test
    void tauxArrondiAUneDecimale() {
        assertEquals(33.3, CalculStats.tauxPourcentage(1, 3));
        assertEquals(100.0, CalculStats.tauxPourcentage(2, 2));
        assertEquals(66.7, CalculStats.tauxPourcentage(2, 3));
    }

    @Test
    void tauxSansConversationVautZero() {
        assertEquals(0.0, CalculStats.tauxPourcentage(0, 0));
    }

    @Test
    void associeLaQuestionAuMessageDEchec() {
        List<LigneMessage> lignes = List.of(
                new LigneMessage(1, Expediteur.BOT, "Bonjour"),
                new LigneMessage(1, Expediteur.CLIENT, "recette pizza"),
                new LigneMessage(1, Expediteur.BOT, "ECHEC"),
                new LigneMessage(2, Expediteur.CLIENT, "Où est ma livraison ?"),
                new LigneMessage(2, Expediteur.BOT, "Voici la réponse"),
                new LigneMessage(2, Expediteur.CLIENT, "Météo"),
                new LigneMessage(2, Expediteur.BOT, "ECHEC"));

        List<String> resultat = CalculStats.questionsSansReponse(lignes, Set.of("ECHEC"));

        assertEquals(List.of("recette pizza", "Météo"), resultat);
    }

    @Test
    void regroupeSansTenirCompteDeLaCasseNiDesAccents() {
        List<QuestionFrequente> resultat = CalculStats.regrouper(
                List.of("recette pizza", "Recette  Pizza", "Météo"), 5);

        assertEquals(2, resultat.size());
        assertEquals("recette pizza", resultat.get(0).getQuestion());
        assertEquals(2, resultat.get(0).getOccurrences());
        assertEquals("Météo", resultat.get(1).getQuestion());
    }

    @Test
    void limiteLeNombreDeResultats() {
        List<QuestionFrequente> resultat = CalculStats.regrouper(List.of("a1", "b2", "c3"), 2);
        assertEquals(2, resultat.size());
    }
}