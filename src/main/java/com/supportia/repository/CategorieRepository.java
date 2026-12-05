package com.supportia.repository;

import com.supportia.model.Categorie;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class CategorieRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public List<Categorie> findAll() {
        return em.createQuery("SELECT c FROM Categorie c ORDER BY c.nom", Categorie.class)
                .getResultList();
    }

    public Categorie findById(Long id) {
        return em.find(Categorie.class, id);
    }

    public Categorie findByNom(String nom) {
        List<Categorie> resultat = em.createQuery(
                        "SELECT c FROM Categorie c WHERE LOWER(c.nom) = :nom", Categorie.class)
                .setParameter("nom", nom.toLowerCase())
                .getResultList();
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    public long compterArticles(Long categorieId) {
        return em.createQuery(
                        "SELECT COUNT(a) FROM Article a WHERE a.categorie.id = :id", Long.class)
                .setParameter("id", categorieId)
                .getSingleResult();
    }

    public Categorie save(Categorie categorie) {
        if (categorie.getId() == null) {
            em.persist(categorie);
            return categorie;
        }
        return em.merge(categorie);
    }

    public void delete(Long id) {
        Categorie categorie = em.find(Categorie.class, id);
        if (categorie != null) {
            em.remove(categorie);
        }
    }
}