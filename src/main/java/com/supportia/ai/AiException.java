package com.supportia.ai;

/** Erreur lors de l'appel à l'IA (délai dépassé, erreur HTTP, réponse illisible...). */
public class AiException extends Exception {

    public AiException(String message) {
        super(message);
    }

    public AiException(String message, Throwable cause) {
        super(message, cause);
    }
}