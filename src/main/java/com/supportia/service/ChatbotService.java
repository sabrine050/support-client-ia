package com.supportia.service;

import com.supportia.ai.AiClient;
import com.supportia.ai.AiException;
import com.supportia.ai.AiMessage;
import com.supportia.model.Article;
import com.supportia.model.Conversation;
import com.supportia.model.Expediteur;
import com.supportia.model.Message;
import com.supportia.model.StatutConversation;
import com.supportia.repository.ConversationRepository;
import com.supportia.repository.MessageRepository;
import com.supportia.service.DecisionBot.Decision;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class ChatbotService {

    private static final Logger LOG = Logger.getLogger(ChatbotService.class.getName());

    static final int LONGUEUR_MAX_QUESTION = 1000;
    static final int HISTORIQUE_MAX = 6;

    static final String MSG_REFORMULER =
            "Je n'ai pas trouvé de réponse dans nos articles d'aide. "
                    + "Pouvez-vous reformuler votre question ? "
                    + "Vous pouvez aussi demander à parler à un agent.";

    static final String MSG_ESCALADE =
            "Je n'arrive toujours pas à vous répondre. "
                    + "Je transfère votre conversation à un agent, qui vous répondra dès que possible.";

    @EJB
    private ConversationService conversationService;

    @EJB
    private ConversationRepository conversationRepository;

    @EJB
    private MessageRepository messageRepository;

    @EJB
    private ArticleService articleService;

    @Inject
    private AiClient aiClient;

    @Inject
    private PublicationEvenements evenements;

    /**
     * Enregistre la question du client, puis, si la conversation est encore au statut BOT,
     * fait répondre le bot (ou escalade vers un agent). Tout se passe dans une transaction.
     */
    public void envoyerQuestion(Long conversationId, Long clientId, String texte) {
        Conversation conversation = conversationService.trouverPourClient(conversationId, clientId);

        String question = texte == null ? "" : texte.trim();
        if (question.isEmpty()) {
            throw new BusinessException("Le message ne peut pas être vide.");
        }
        if (question.length() > LONGUEUR_MAX_QUESTION) {
            throw new BusinessException("Le message est trop long (" + LONGUEUR_MAX_QUESTION
                    + " caractères maximum).");
        }
        if (conversation.getStatut() == StatutConversation.CLOSE) {
            throw new BusinessException("Cette conversation est terminée.");
        }

        // L'historique est lu AVANT d'ajouter la nouvelle question
        List<AiMessage> historique = construireHistorique(
                messageRepository.findByConversation(conversationId));

        enregistrer(conversation, Expediteur.CLIENT, question, List.of());

        // Le bot se tait dès que la conversation n'est plus au statut BOT
        if (!DecisionBot.botActif(conversation.getStatut())) {
            return;
        }

        List<Article> extraits = articleService.trouverPourQuestion(question);
        String reponse = chercherReponse(question, historique, extraits);
        boolean reponseObtenue = reponse != null && !reponse.isBlank();

        Decision decision = DecisionBot.apresTentative(
                conversation.getStatut(), conversation.getEchecsConsecutifs(), reponseObtenue);
        conversation.setEchecsConsecutifs(decision.echecsConsecutifs());

        switch (decision.action()) {
            case REPONDRE ->
                    enregistrer(conversation, Expediteur.BOT, reponse, extraits);
            case DEMANDER_REFORMULATION ->
                    enregistrer(conversation, Expediteur.BOT, MSG_REFORMULER, List.of());
            case ESCALADER -> {
                conversation.setStatut(StatutConversation.EN_ATTENTE);
                enregistrer(conversation, Expediteur.BOT, MSG_ESCALADE, List.of());
                evenements.statut(conversation);
            }
            case IGNORER -> { }
        }
        conversationRepository.save(conversation);
    }

    // ---- méthodes internes ----

    /** Appelle l'IA si des articles ont été trouvés ; renvoie null en cas d'échec. */
    private String chercherReponse(String question, List<AiMessage> historique,
                                   List<Article> extraits) {
        if (extraits.isEmpty()) {
            return null; // aucun article publié ne correspond : l'IA n'est même pas appelée
        }
        try {
            return aiClient.repondre(question, extraits, historique);
        } catch (AiException e) {
            LOG.log(Level.WARNING, "Appel à l''IA en échec : {0}", e.getMessage());
            return null; // API en panne : compte comme un échec, sans annuler la transaction
        }
    }

    private List<AiMessage> construireHistorique(List<Message> messages) {
        List<AiMessage> historique = new ArrayList<>();
        for (Message m : messages) {
            if (m.getExpediteur() == Expediteur.CLIENT) {
                historique.add(new AiMessage("user", m.getContenu()));
            } else if (m.getExpediteur() == Expediteur.BOT && !m.getSources().isEmpty()) {
                historique.add(new AiMessage("assistant", m.getContenu()));
            }
        }
        int debut = Math.max(0, historique.size() - HISTORIQUE_MAX);
        return new ArrayList<>(historique.subList(debut, historique.size()));
    }

    private void enregistrer(Conversation conversation, Expediteur expediteur, String contenu,
                             Collection<Article> sources) {
        Message message = new Message();
        message.setConversation(conversation);
        message.setExpediteur(expediteur);
        message.setContenu(contenu);
        message.setSources(new LinkedHashSet<>(sources));
        messageRepository.save(message);
        evenements.message(message);
    }
}