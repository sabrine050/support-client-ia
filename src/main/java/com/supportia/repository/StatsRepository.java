package com.supportia.repository;

import com.supportia.model.Expediteur;
import com.supportia.model.StatutConversation;
import com.supportia.model.Role;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class StatsRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public long compterConversations() {
        return em.createQuery("SELECT COUNT(c) FROM Conversation c", Long.class)
                .getSingleResult();
    }

    /** Conversations où le client a posé au moins une question. */
    public long compterConversationsAvecQuestion() {
        return em.createQuery(
                        "SELECT COUNT(c) FROM Conversation c WHERE EXISTS ("
                                + "SELECT m.id FROM Message m"
                                + " WHERE m.conversation = c AND m.expediteur = :client)",
                        Long.class)
                .setParameter("client", Expediteur.CLIENT)
                .getSingleResult();
    }

    /** Avec question, toujours au statut BOT, et dernière tentative du bot réussie. */
    public long compterResoluesParBot() {
        return em.createQuery(
                        "SELECT COUNT(c) FROM Conversation c"
                                + " WHERE c.statut = :bot AND c.echecsConsecutifs = 0"
                                + " AND EXISTS (SELECT m.id FROM Message m"
                                + " WHERE m.conversation = c AND m.expediteur = :client)",
                        Long.class)
                .setParameter("bot", StatutConversation.BOT)
                .setParameter("client", Expediteur.CLIENT)
                .getSingleResult();
    }

    /** Tous les messages, dans l'ordre chronologique de chaque conversation. */
    public List<Object[]> messagesChronologiques() {
        return em.createQuery(
                        "SELECT m.conversation.id, m.expediteur, m.contenu FROM Message m"
                                + " ORDER BY m.conversation.id, m.dateEnvoi, m.id",
                        Object[].class)
                .getResultList();
    }

    /** Pour chaque catégorie : nombre de réponses du bot qui citent un de ses articles. */
    public List<Object[]> volumeParCategorie() {
        return em.createQuery(
                        "SELECT c.nom, COUNT(DISTINCT m) FROM Message m"
                                + " JOIN m.sources a JOIN a.categorie c"
                                + " GROUP BY c.nom"
                                + " ORDER BY COUNT(DISTINCT m) DESC, c.nom",
                        Object[].class)
                .getResultList();
    }
    public long compterParStatut(StatutConversation statut) {
        return em.createQuery(
                        "SELECT COUNT(c) FROM Conversation c WHERE c.statut = :statut", Long.class)
                .setParameter("statut", statut)
                .getSingleResult();
    }

    /** Par agent : nom, conversations prises, conversations clôturées, note moyenne. */
    public List<Object[]> statsParAgent() {
        return em.createQuery(
                        "SELECT u.id, u.nom, COUNT(c),"
                                + " SUM(CASE WHEN c.statut = :close THEN 1 ELSE 0 END),"
                                + " AVG(c.satisfaction)"
                                + " FROM Utilisateur u LEFT JOIN Conversation c ON c.agent = u"
                                + " WHERE u.role = :role"
                                + " GROUP BY u.id, u.nom ORDER BY u.nom",
                        Object[].class)
                .setParameter("close", StatutConversation.CLOSE)
                .setParameter("role", Role.AGENT)
                .getResultList();
    }
}