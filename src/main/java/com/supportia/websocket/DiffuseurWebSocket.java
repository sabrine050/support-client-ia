package com.supportia.websocket;

import com.supportia.service.EvenementConversation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.json.Json;
import jakarta.websocket.Session;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Tient la liste des connexions par conversation et leur envoie les événements. */
@ApplicationScoped
public class DiffuseurWebSocket {

    static final String CLE_CONVERSATION = "conversationId";

    private static final Logger LOG = Logger.getLogger(DiffuseurWebSocket.class.getName());

    private final Map<Long, Set<Session>> abonnes = new ConcurrentHashMap<>();

    public void abonner(Long conversationId, Session session) {
        abonnes.computeIfAbsent(conversationId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void desabonner(Session session) {
        Object id = session.getUserProperties().get(CLE_CONVERSATION);
        if (id instanceof Long) {
            Set<Session> sessions = abonnes.get(id);
            if (sessions != null) {
                sessions.remove(session);
            }
        }
    }

    /** Appelé par CDI APRÈS le commit de la transaction qui a publié l'événement. */
    void recevoir(@Observes(during = TransactionPhase.AFTER_SUCCESS) EvenementConversation e) {
        Set<Session> sessions = abonnes.get(e.conversationId());
        if (sessions == null || sessions.isEmpty()) {
            return;
        }
        String json = Json.createObjectBuilder()
                .add("type", e.type())
                .add("id", e.messageId())
                .add("conversationId", e.conversationId())
                .add("expediteur", e.expediteur())
                .add("contenu", e.contenu())
                .add("statut", e.statut())
                .add("date", e.date().toString())
                .build()
                .toString();
        for (Session session : sessions) {
            envoyer(session, json, sessions);
        }
    }

    private void envoyer(Session session, String json, Set<Session> sessions) {
        if (!session.isOpen()) {
            sessions.remove(session);
            return;
        }
        try {
            synchronized (session) {            // un seul envoi à la fois par connexion
                session.getBasicRemote().sendText(json);
            }
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Envoi WebSocket impossible : {0}", ex.getMessage());
            sessions.remove(session);
        }
    }
}