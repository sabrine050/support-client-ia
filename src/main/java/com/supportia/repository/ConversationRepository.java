package com.supportia.repository;

import com.supportia.model.Conversation;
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

    public Conversation save(Conversation conversation) {
        if (conversation.getId() == null) {
            em.persist(conversation);
            return conversation;
        }
        return em.merge(conversation);
    }
}