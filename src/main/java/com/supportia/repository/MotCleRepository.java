package com.supportia.repository;

import com.supportia.model.MotCle;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class MotCleRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public List<MotCle> findAll() {
        return em.createQuery("SELECT m FROM MotCle m ORDER BY m.libelle", MotCle.class).getResultList();
    }

    public MotCle findById(Long id) {
        return em.find(MotCle.class, id);
    }

    public List<MotCle> findByLibelle(String libelle) {
        return em.createQuery("SELECT m FROM MotCle m WHERE LOWER(m.libelle) = LOWER(:libelle)", MotCle.class).setParameter("libelle", libelle).getResultList();
    }

    public long countArticles(Long motCleId) {
        return em.createQuery("SELECT COUNT(a) FROM Article a JOIN a.motsCles m WHERE m.id = :id", Long.class).setParameter("id", motCleId).getSingleResult();
    }

    public MotCle save(MotCle motCle) {
        if (motCle.getId() == null) {
            em.persist(motCle);
            return motCle;
        }
        return em.merge(motCle);
    }

    public void delete(Long id) {
        MotCle motCle = em.find(MotCle.class, id);
        if (motCle != null) {
            em.remove(motCle);
        }
    }
}