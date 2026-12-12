package com.supportia.service;

import java.time.LocalDateTime;

/**
 * Ce qui se passe dans une conversation, au format JSON convenu avec le WebSocket :
 * {type, conversationId, expediteur, contenu, statut, date} (plus "id" du message pour éviter les doublons).
 * type vaut MESSAGE ou CHANGEMENT_STATUT. Pour un changement de statut, expediteur et contenu sont vides.
 */
public record EvenementConversation(String type, long messageId, long conversationId,
                                    String expediteur, String contenu, String statut,
                                    LocalDateTime date) { }