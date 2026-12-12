package com.supportia.service;

import com.supportia.model.Conversation;
import com.supportia.model.Expediteur;
import com.supportia.model.Message;
import com.supportia.model.StatutConversation;
import com.supportia.model.Utilisateur;
import com.supportia.repository.ConversationRepository;
import com.supportia.repository.MessageRepository;
import com.supportia.repository.UtilisateurRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;

@Stateless
public class ConversationService {

    static final String MESSAGE_ACCUEIL =
            "Bonjour ! Posez-moi votre question, je cherche la réponse dans nos articles d'aide.";

    static final String MESSAGE_TRANSFERT =
            "Votre demande a été transmise à un agent. Il vous répondra dès que possible.";

    @EJB
    private ConversationRepository conversationRepository;

    @EJB
    private MessageRepository messageRepository;

    @EJB
    private UtilisateurRepository utilisateurRepository;

    @Inject
    private PublicationEvenements evenements;

    /** Ouvre une nouvelle conversation (statut BOT) avec un message d'accueil du bot. */
    public Conversation demarrer(Long clientId) {
        Utilisateur client = clientId == null ? null : utilisateurRepository.findById(clientId);
        if (client == null || !client.isActif()) {
            throw new BusinessException("Client introuvable : reconnectez-vous.");
        }
        Conversation conversation = new Conversation();
        conversation.setClient(client);
        conversationRepository.save(conversation);

        enregistrerMessageBot(conversation, MESSAGE_ACCUEIL);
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

    /**
     * Transfert manuel demandé par le client : la conversation passe de BOT à EN_ATTENTE.
     * Impossible dès que le statut n'est plus BOT (déjà transférée, prise en charge ou close).
     */
    public Conversation transferer(Long conversationId, Long clientId) {
        Conversation conversation = trouverPourClient(conversationId, clientId);
        if (!DecisionBot.transfertManuelPossible(conversation.getStatut())) {
            throw new BusinessException(
                    "Le transfert n'est possible que pendant l'échange avec l'assistant.");
        }
        conversation.setStatut(StatutConversation.EN_ATTENTE);
        conversationRepository.save(conversation);
        enregistrerMessageBot(conversation, MESSAGE_TRANSFERT);
        evenements.statut(conversation);
        return conversation;
    }

    /** Note de satisfaction (1 à 5), une seule fois, uniquement après la clôture. */
    public Conversation noter(Long conversationId, Long clientId, Integer note) {
        Conversation conversation = trouverPourClient(conversationId, clientId);
        if (!NotationPolicy.notationPossible(conversation.getStatut())) {
            throw new BusinessException(
                    "Vous pourrez noter la conversation une fois qu'elle sera terminée.");
        }
        if (conversation.getSatisfaction() != null) {
            throw new BusinessException("Cette conversation a déjà été notée.");
        }
        if (!NotationPolicy.noteValide(note)) {
            throw new BusinessException("La note doit être comprise entre "
                    + NotationPolicy.NOTE_MIN + " et " + NotationPolicy.NOTE_MAX + ".");
        }
        conversation.setSatisfaction(note);
        return conversationRepository.save(conversation);
    }

    private void enregistrerMessageBot(Conversation conversation, String contenu) {
        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteur(Expediteur.BOT);
        message.setContenu(contenu);
        messageRepository.save(message);
        evenements.message(message);
    }
}