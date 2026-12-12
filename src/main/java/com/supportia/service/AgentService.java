package com.supportia.service;

import com.supportia.model.Conversation;
import com.supportia.model.Expediteur;
import com.supportia.model.Message;
import com.supportia.model.Role;
import com.supportia.model.StatutConversation;
import com.supportia.model.Utilisateur;
import com.supportia.repository.ConversationRepository;
import com.supportia.repository.MessageRepository;
import com.supportia.repository.UtilisateurRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;

@Stateless
public class AgentService {

    static final int LONGUEUR_MAX = 1000;

    @EJB
    private ConversationRepository conversationRepository;

    @EJB
    private MessageRepository messageRepository;

    @EJB
    private UtilisateurRepository utilisateurRepository;

    @Inject
    private PublicationEvenements evenements;

    public List<Conversation> fileAttente() {
        return conversationRepository.findByStatut(StatutConversation.EN_ATTENTE);
    }

    public List<Conversation> conversationsDe(Long agentId, StatutConversation statut) {
        return conversationRepository.findByAgentEtStatut(agentId, statut);
    }

    /** Conversation visible par cet agent (en attente, ou la sienne). */
    public Conversation trouverPourAgent(Long conversationId, Long agentId) {
        Conversation conversation = conversationId == null
                ? null : conversationRepository.findById(conversationId);
        if (conversation == null
                || !ConversationPolicy.agentPeutVoir(conversation.getStatut(),
                idAgent(conversation), agentId)) {
            throw new BusinessException("Conversation introuvable.");
        }
        return conversation;
    }

    public List<Message> messagesPourAgent(Long conversationId, Long agentId) {
        trouverPourAgent(conversationId, agentId);
        return messageRepository.findByConversation(conversationId);
    }

    /**
     * Prise en charge exclusive. Deux garde-fous : le statut doit être EN_ATTENTE, et
     * @Version fait échouer la transaction si deux agents valident exactement en même temps.
     */
    public Conversation prendreEnCharge(Long conversationId, Long agentId) {
        Utilisateur agent = agentActif(agentId);
        Conversation conversation = conversationId == null
                ? null : conversationRepository.findById(conversationId);
        if (conversation == null) {
            throw new BusinessException("Conversation introuvable.");
        }
        if (!ConversationPolicy.priseEnChargePossible(conversation.getStatut())) {
            throw new BusinessException("Cette conversation n'est plus en attente : "
                    + "un autre agent l'a peut-être déjà prise en charge.");
        }
        conversation.setAgent(agent);
        conversation.setStatut(StatutConversation.PRISE_EN_CHARGE);
        conversationRepository.save(conversation);

        enregistrerMessage(conversation, Expediteur.BOT,
                "L'agent " + agent.getNom() + " a pris en charge votre conversation.");
        evenements.statut(conversation);
        return conversation;
    }

    public void repondre(Long conversationId, Long agentId, String contenu) {
        Conversation conversation = conversationDeLAgent(conversationId, agentId);
        if (!ConversationPolicy.reponseAgentPossible(conversation.getStatut())) {
            throw new BusinessException("Cette conversation n'est plus en cours de prise en charge.");
        }
        String texte = contenu == null ? "" : contenu.trim();
        if (texte.isEmpty()) {
            throw new BusinessException("Le message ne peut pas être vide.");
        }
        if (texte.length() > LONGUEUR_MAX) {
            throw new BusinessException("Le message est trop long (" + LONGUEUR_MAX
                    + " caractères maximum).");
        }
        enregistrerMessage(conversation, Expediteur.AGENT, texte);
    }

    /** Clôture : statut CLOSE et date de fin, ce qui rend la notation possible côté client. */
    public Conversation cloturer(Long conversationId, Long agentId) {
        Conversation conversation = conversationDeLAgent(conversationId, agentId);
        if (!ConversationPolicy.cloturePossible(conversation.getStatut())) {
            throw new BusinessException("Cette conversation n'est pas en cours de prise en charge.");
        }
        conversation.setStatut(StatutConversation.CLOSE);
        conversation.setDateFin(LocalDateTime.now());
        conversationRepository.save(conversation);

        enregistrerMessage(conversation, Expediteur.BOT,
                "La conversation est terminée. Vous pouvez maintenant la noter.");
        evenements.statut(conversation);
        return conversation;
    }

    // ---- méthodes internes ----

    private Utilisateur agentActif(Long agentId) {
        Utilisateur agent = agentId == null ? null : utilisateurRepository.findById(agentId);
        if (agent == null || !agent.isActif() || agent.getRole() != Role.AGENT) {
            throw new BusinessException("Agent introuvable ou compte désactivé.");
        }
        return agent;
    }

    /** La conversation doit exister ET avoir cet agent comme agent. */
    private Conversation conversationDeLAgent(Long conversationId, Long agentId) {
        Conversation conversation = conversationId == null
                ? null : conversationRepository.findById(conversationId);
        if (conversation == null || agentId == null || !agentId.equals(idAgent(conversation))) {
            throw new BusinessException("Conversation introuvable.");
        }
        return conversation;
    }

    private Long idAgent(Conversation conversation) {
        return conversation.getAgent() == null ? null : conversation.getAgent().getId();
    }

    private void enregistrerMessage(Conversation conversation, Expediteur expediteur,
                                    String contenu) {
        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteur(expediteur);
        message.setContenu(contenu);
        messageRepository.save(message);
        evenements.message(message);
    }
}