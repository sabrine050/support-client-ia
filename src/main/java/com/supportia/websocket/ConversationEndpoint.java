package com.supportia.websocket;

import com.supportia.model.Role;
import com.supportia.security.SessionUtilisateur;
import com.supportia.service.AgentService;
import com.supportia.service.BusinessException;
import com.supportia.service.ConversationService;
import com.supportia.service.UtilisateurService;
import jakarta.ejb.EJBException;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.io.StringReader;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * WebSocket d'une conversation : /ws/conversations/{id}.
 * Le client et l'agent concernés reçoivent les messages et les changements de statut ;
 * seul l'agent de la conversation peut envoyer un message par cette connexion.
 */
@ServerEndpoint(value = "/ws/conversations/{id}", configurator = HttpSessionConfigurator.class)
public class ConversationEndpoint {

    private static final Logger LOG = Logger.getLogger(ConversationEndpoint.class.getName());

    private static final String CLE_UTILISATEUR = "utilisateurId";
    private static final String CLE_ROLE = "role";

    @Inject
    private ConversationService conversationService;

    @Inject
    private AgentService agentService;

    @Inject
    private UtilisateurService utilisateurService;

    @Inject
    private DiffuseurWebSocket diffuseur;

    @OnOpen
    public void ouvrir(Session session, EndpointConfig config, @PathParam("id") String idTexte)
            throws IOException {

        Long utilisateurId = null;
        Role role = null;
        try {
            HttpSession http = (HttpSession) config.getUserProperties()
                    .get(HttpSessionConfigurator.CLE_SESSION_HTTP);
            utilisateurId = SessionUtilisateur.id(http);
            role = SessionUtilisateur.role(http);
        } catch (IllegalStateException e) {
            // session HTTP invalidée (déconnexion) : accès refusé ci-dessous
        }
        Long conversationId = lireId(idTexte);

        try {
            if (utilisateurId == null || !utilisateurService.estActif(utilisateurId)) {
                throw new BusinessException("Non connecté.");
            }
            if (role == Role.CLIENT) {
                conversationService.trouverPourClient(conversationId, utilisateurId);
            } else if (role == Role.AGENT) {
                agentService.trouverPourAgent(conversationId, utilisateurId);
            } else {
                throw new BusinessException("Accès refusé.");
            }
        } catch (BusinessException e) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Acces refuse"));
            return;
        }

        session.getUserProperties().put(CLE_UTILISATEUR, utilisateurId);
        session.getUserProperties().put(CLE_ROLE, role);
        session.getUserProperties().put(DiffuseurWebSocket.CLE_CONVERSATION, conversationId);
        diffuseur.abonner(conversationId, session);
    }

    @OnMessage
    public void recevoir(String texte, Session session) {
        Role role = (Role) session.getUserProperties().get(CLE_ROLE);
        if (role != Role.AGENT) {
            envoyerErreur(session, "Seul l'agent peut envoyer un message ici.");
            return;
        }
        // La conversation vient de l'URL de la connexion, jamais du contenu du message
        Long conversationId = (Long) session.getUserProperties()
                .get(DiffuseurWebSocket.CLE_CONVERSATION);
        Long agentId = (Long) session.getUserProperties().get(CLE_UTILISATEUR);

        try (JsonReader lecteur = Json.createReader(new StringReader(texte))) {
            JsonObject json = lecteur.readObject();
            if (!"MESSAGE".equals(json.getString("type", ""))) {
                envoyerErreur(session, "Type de message inconnu.");
                return;
            }
            agentService.repondre(conversationId, agentId, json.getString("contenu", ""));
        } catch (JsonException | ClassCastException e) {
            envoyerErreur(session, "Message illisible.");
        } catch (BusinessException e) {
            envoyerErreur(session, e.getMessage());
        } catch (EJBException e) {
            envoyerErreur(session, "Envoi impossible, réessayez.");
        }
    }

    @OnClose
    public void fermer(Session session) {
        diffuseur.desabonner(session);
    }

    @OnError
    public void erreur(Session session, Throwable erreur) {
        LOG.log(Level.WARNING, "Erreur WebSocket : {0}", erreur.getMessage());
        diffuseur.desabonner(session);
    }

    private void envoyerErreur(Session session, String message) {
        String json = Json.createObjectBuilder()
                .add("type", "ERREUR")
                .add("contenu", message)
                .build()
                .toString();
        try {
            synchronized (session) {
                session.getBasicRemote().sendText(json);
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Réponse d''erreur impossible : {0}", e.getMessage());
        }
    }

    private Long lireId(String valeur) {
        try {
            return valeur == null ? null : Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}