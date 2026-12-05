package com.supportia.ai;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.supportia.model.Article;
import java.util.List;
import org.junit.jupiter.api.Test;

class MockAiClientTest {

    @Test
    void laReponseContientLeTitreEtUnExtraitDeLArticle() throws Exception {
        Article article = new Article();
        article.setTitre("Suivre ma livraison");
        article.setContenu("Utilisez le numéro de suivi reçu par email.");

        String reponse = new MockAiClient()
                .repondre("Comment suivre ma livraison ?", List.of(article), List.of());

        assertTrue(reponse.contains("Suivre ma livraison"));
        assertTrue(reponse.contains("numéro de suivi"));
    }

    @Test
    void sansExtraitLeMockLeveUneAiException() {
        assertThrows(AiException.class,
                () -> new MockAiClient().repondre("question", List.of(), List.of()));
    }
}