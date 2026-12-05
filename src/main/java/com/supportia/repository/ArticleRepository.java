package com.supportia.repository;

import com.supportia.model.Article;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.List;

@Stateless
public class ArticleRepository {

    @PersistenceContext(unitName = "supportPU")
    private EntityManager em;

    public List<Article> rechercher(String texte) {
        String base = "SELECT DISTINCT a FROM Article a LEFT JOIN FETCH a.motsCles";
        String ordre = " ORDER BY a.dateCreation DESC, a.id DESC";

        if (texte == null || texte.isBlank()) {
            return em.createQuery(base + ordre, Article.class).getResultList();
        }

        String filtre = " WHERE LOWER(a.titre) LIKE :motif"
                + " OR LOWER(a.contenu) LIKE :motif"
                + " OR a.id IN (SELECT a2.id FROM Article a2 JOIN a2.motsCles m"
                + " WHERE LOWER(m.libelle) LIKE :motif)";

        TypedQuery<Article> query = em.createQuery(base + filtre + ordre, Article.class);
        query.setParameter("motif", "%" + texte.trim().toLowerCase() + "%");
        return query.getResultList();
    }

    public Article findById(Long id) {
        List<Article> resultat = em.createQuery(
                        "SELECT DISTINCT a FROM Article a LEFT JOIN FETCH a.motsCles WHERE a.id = :id",
                        Article.class)
                .setParameter("id", id)
                .getResultList();
        return resultat.isEmpty() ? null : resultat.get(0);
    }

    public Article save(Article article) {
        if (article.getId() == null) {
            em.persist(article);
            return article;
        }
        return em.merge(article);
    }

    public void delete(Long id) {
        Article article = em.find(Article.class, id);
        if (article != null) {
            em.remove(article);
        }
    }
    public List<Article> rechercherPublies(List<String> termes) {
        if (termes.isEmpty()) {
            return List.of();
        }
        StringBuilder jpql = new StringBuilder(
                "SELECT DISTINCT a FROM Article a LEFT JOIN FETCH a.motsCles"
                        + " WHERE a.publie = true AND (");
        for (int i = 0; i < termes.size(); i++) {
            if (i > 0) {
                jpql.append(" OR ");
            }
            jpql.append("LOWER(a.titre) LIKE :t").append(i)
                    .append(" OR LOWER(a.contenu) LIKE :t").append(i)
                    .append(" OR a.id IN (SELECT a2.id FROM Article a2 JOIN a2.motsCles m")
                    .append(" WHERE LOWER(m.libelle) LIKE :t").append(i).append(")");
        }
        jpql.append(")");

        TypedQuery<Article> query = em.createQuery(jpql.toString(), Article.class);
        for (int i = 0; i < termes.size(); i++) {
            query.setParameter("t" + i, "%" + termes.get(i) + "%");
        }
        return query.getResultList();
    }
}