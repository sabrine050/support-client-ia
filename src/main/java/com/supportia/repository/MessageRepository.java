package com.supportia.repository;

import com.supportia.model.Message;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class MessageRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public Message save(Message message) {
        em.persist(message);
        return message;
    }

    /** Messages d'une conversation, avec leurs articles sources, dans l'ordre chronologique. */
    public List<Message> findByConversation(Long conversationId) {
        return em.createQuery(
                        "SELECT DISTINCT m FROM Message m LEFT JOIN FETCH m.sources"
                                + " WHERE m.conversation.id = :id"
                                + " ORDER BY m.dateEnvoi, m.id", Message.class)
                .setParameter("id", conversationId)
                .getResultList();
    }
}