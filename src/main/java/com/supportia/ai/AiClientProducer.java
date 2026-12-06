package com.supportia.ai;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

/** Choisit l'implémentation de l'IA. Pour l'instant : toujours le mode simulé. */
@ApplicationScoped
public class AiClientProducer {

    @Produces
    public AiClient aiClient() {
        return new MockAiClient();
    }
}