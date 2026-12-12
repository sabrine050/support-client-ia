package com.supportia.repository;

import com.supportia.model.Conversation;
import com.supportia.model.StatutConversation;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ConversationRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public Conversation findById(Long id) {
        return em.find(Conversation.class, id);
    }

    public List<Conversation> findByClient(Long clientId) {
        return em.createQuery(
                        "SELECT c FROM Conversation c WHERE c.client.id = :clientId"
                                + " ORDER BY c.dateDebut DESC, c.id DESC", Conversation.class)
                .setParameter("clientId", clientId)
                .getResultList();
    }

    /** File d'attente : les plus anciennes d'abord. */
    public List<Conversation> findByStatut(StatutConversation statut) {
        return em.createQuery(
                        "SELECT c FROM Conversation c WHERE c.statut = :statut"
                                + " ORDER BY c.dateDebut, c.id", Conversation.class)
                .setParameter("statut", statut)
                .getResultList();
    }

    public List<Conversation> findByAgentEtStatut(Long agentId, StatutConversation statut) {
        return em.createQuery(
                        "SELECT c FROM Conversation c"
                                + " WHERE c.agent.id = :agentId AND c.statut = :statut"
                                + " ORDER BY c.dateDebut DESC, c.id DESC", Conversation.class)
                .setParameter("agentId", agentId)
                .setParameter("statut", statut)
                .getResultList();
    }

    public Conversation save(Conversation conversation) {
        if (conversation.getId() == null) {
            em.persist(conversation);
            return conversation;
        }
        return em.merge(conversation);
    }
}