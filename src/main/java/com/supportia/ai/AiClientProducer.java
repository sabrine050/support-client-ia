package com.supportia.ai;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Choisit l'implémentation de l'IA selon la configuration (jamais écrite dans le code) :
 *   AI_MODE            "reel" pour l'API, sinon mode simulé (défaut)
 *   AI_API_KEY         clé de l'API (obligatoire en mode réel)
 *   AI_MODEL           modèle utilisé (défaut : claude-haiku-5-5)
 *   AI_TIMEOUT_SECONDS délai maximal d'un appel (défaut : 15)
 */
@ApplicationScoped
public class AiClientProducer {

    private static final Logger LOG = Logger.getLogger(AiClientProducer.class.getName());

    @Produces
    public AiClient aiClient() {
        if (!"reel".equalsIgnoreCase(lire("AI_MODE", "mock"))) {
            LOG.info("Client IA : mode simulé.");
            return new MockAiClient();
        }
        String cle = lire("AI_API_KEY", "");
        if (cle.isEmpty()) {
            LOG.warning("AI_MODE=reel mais AI_API_KEY est absente : mode simulé utilisé.");
            return new MockAiClient();
        }
        String modele = lire("AI_MODEL", "claude-haiku-5-5");
        int secondes;
        try {
            secondes = Integer.parseInt(lire("AI_TIMEOUT_SECONDS", "15"));
        } catch (NumberFormatException e) {
            secondes = 15;
        }
        LOG.log(Level.INFO, "Client IA : mode réel, modèle {0}.", modele);
        return new RealAiClient(cle, modele, Duration.ofSeconds(secondes));
    }

    /** Variable d'environnement, sinon propriété système (AI_MODE devient ai.mode). */
    private static String lire(String nom, String defaut) {
        String valeur = System.getenv(nom);
        if (valeur == null || valeur.isBlank()) {
            valeur = System.getProperty(nom.toLowerCase().replace('_', '.'));
        }
        return valeur == null || valeur.isBlank() ? defaut : valeur.trim();
    }
}