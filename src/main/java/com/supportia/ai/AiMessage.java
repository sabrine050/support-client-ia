package com.supportia.ai;

/** Un message de l'historique envoyé à l'IA. role vaut "user" ou "assistant". */
public record AiMessage(String role, String contenu) { }