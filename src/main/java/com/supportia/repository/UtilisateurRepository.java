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
}