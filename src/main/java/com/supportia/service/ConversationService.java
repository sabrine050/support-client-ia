package com.supportia.service;

import com.supportia.model.Conversation;
import com.supportia.model.Expediteur;
import com.supportia.model.Message;
import com.supportia.model.Utilisateur;
import com.supportia.repository.ConversationRepository;
import com.supportia.repository.MessageRepository;
import com.supportia.repository.UtilisateurRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.util.List;

@Stateless
public class ConversationService {

    static final String MESSAGE_ACCUEIL =
            "Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d'aide.";

    @EJB
    private ConversationRepository conversationRepository;

    @EJB
    private MessageRepository messageRepository;

    @EJB
    private UtilisateurRepository utilisateurRepository;

    /** Ouvre une nouvelle conversation (statut BOT) avec un message d'accueil du bot. */
    public Conversation demarrer(Long clientId) {
        Utilisateur client = clientId == null ? null : utilisateurRepository.findById(clientId);
        if (client == null || !client.isActif()) {
            throw new BusinessException("Client introuvable : reconnectez-vous.");
        }
        Conversation conversation = new Conversation();
        conversation.setClient(client);
        conversationRepository.save(conversation);

        Message accueil = new Message();
        accueil.setConversation(conversation);
        accueil.setExpediteur(Expediteur.BOT);
        accueil.setContenu(MESSAGE_ACCUEIL);
        messageRepository.save(accueil);
        return conversation;
    }

    public List<Conversation> listerPourClient(Long clientId) {
        return conversationRepository.findByClient(clientId);
    }

    /**
     * Une conversation n'est visible que par son client. Le message est identique
     * si elle n'existe pas ou si elle appartient à quelqu'un d'autre.
     */
    public Conversation trouverPourClient(Long conversationId, Long clientId) {
        Conversation conversation = conversationId == null
                ? null : conversationRepository.findById(conversationId);
        if (conversation == null || clientId == null
                || !conversation.getClient().getId().equals(clientId)) {
            throw new BusinessException("Conversation introuvable.");
        }
        return conversation;
    }

    public List<Message> messagesPourClient(Long conversationId, Long clientId) {
        trouverPourClient(conversationId, clientId);
        return messageRepository.findByConversation(conversationId);
    }
}