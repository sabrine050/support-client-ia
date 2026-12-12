package com.supportia.repository;

import com.supportia.model.Utilisateur;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class UtilisateurRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public Utilisateur findById(Long id) {
        return em.find(Utilisateur.class, id);
    }

    public Utilisateur findByEmail(String email) {
        List<Utilisateur> resultat = em.createQuery(
                        "SELECT u FROM Utilisateur u WHERE LOWER(u.email) = :email",
                        Utilisateur.class)
                .setParameter("email", email.toLowerCase())
                .getResultList();
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    public List<Utilisateur> findAll() {
        return em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.nom", Utilisateur.class)
                .getResultList();
    }

    public Utilisateur save(Utilisateur utilisateur) {
        if (utilisateur.getId() == null) {
            em.persist(utilisateur);
            return utilisateur;
        }
        return em.merge(utilisateur);
    }

    public long compterArticles(Long auteurId) {
        return em.createQuery(
                        "SELECT COUNT(a) FROM Article a WHERE a.auteur.id = :id", Long.class)
                .setParameter("id", auteurId)
                .getSingleResult();
    }

    public long compterConversations(Long utilisateurId) {
        return em.createQuery(
                        "SELECT COUNT(c) FROM Conversation c"
                                + " WHERE c.client.id = :id OR c.agent.id = :id", Long.class)
                .setParameter("id", utilisateurId)
                .getSingleResult();
    }

    public void delete(Long id) {
        Utilisateur utilisateur = em.find(Utilisateur.class, id);
        if (utilisateur != null) {
            em.remove(utilisateur);
        }
    }
}