package com.supportia.service;

import com.supportia.model.Conversation;
import com.supportia.model.Message;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import java.time.LocalDateTime;

/** Publie les événements de conversation. Les abonnés (WebSocket) les reçoivent après le commit. */
@ApplicationScoped
public class PublicationEvenements {

    @Inject
    private Event<EvenementConversation> evenements;

    public void message(Message message) {
        Conversation conversation = message.getConversation();
        evenements.fire(new EvenementConversation("MESSAGE", message.getId(), conversation.getId(),
                message.getExpediteur().name(), message.getContenu(),
                conversation.getStatut().name(), message.getDateEnvoi()));
    }

    public void statut(Conversation conversation) {
        evenements.fire(new EvenementConversation("CHANGEMENT_STATUT", 0L, conversation.getId(),
                "", "", conversation.getStatut().name(), LocalDateTime.now()));
    }
}