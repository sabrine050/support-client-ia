package com.supportia.service;

import com.supportia.model.Article;
import com.supportia.model.Categorie;
import com.supportia.model.MotCle;
import com.supportia.model.Utilisateur;
import com.supportia.repository.ArticleRepository;
import com.supportia.repository.CategorieRepository;
import com.supportia.repository.MotCleRepository;
import com.supportia.repository.UtilisateurRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Stateless
public class ArticleService {

    private static final int MAX_EXTRAITS = 3;

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @EJB
    private ArticleRepository articleRepository;

    @EJB
    private MotCleRepository motCleRepository;

    @EJB
    private CategorieRepository categorieRepository;

    @EJB
    private UtilisateurRepository utilisateurRepository;

    /** Les articles publiés les plus pertinents pour une question (3 au maximum). */
    public List<Article> trouverPourQuestion(String question) {
        List<String> termes = RechercheTexte.extraireTermes(question);
        if (termes.isEmpty()) {
            return List.of();
        }
        List<Article> candidats = new ArrayList<>(articleRepository.rechercherPublies(termes));
        candidats.sort(Comparator
                .comparingInt((Article a) -> RechercheTexte.score(a, termes)).reversed());
        return candidats.size() > MAX_EXTRAITS
                ? new ArrayList<>(candidats.subList(0, MAX_EXTRAITS))
                : candidats;
    }

    public List<Article> lister(String recherche) {
        return articleRepository.rechercher(recherche);
    }

    public Article trouver(Long id) {
        Article article = articleRepository.findById(id);
        if (article == null) {
            throw new BusinessException("Article introuvable.");
        }
        return article;
    }

    public Article creer(String titre, String contenu, boolean publie,
                         Long categorieId, Long auteurId, List<Long> motCleIds) {
        Article article = new Article();
        remplir(article, titre, contenu, publie, categorieId, motCleIds);

        Utilisateur auteur = auteurId == null ? null : utilisateurRepository.findById(auteurId);
        if (auteur == null) {
            throw new BusinessException("Auteur introuvable : reconnectez-vous.");
        }
        article.setAuteur(auteur);
        return articleRepository.save(article);
    }

    public Article modifier(Long id, String titre, String contenu, boolean publie,
                            Long categorieId, List<Long> motCleIds) {
        Article article = trouver(id);
        remplir(article, titre, contenu, publie, categorieId, motCleIds);
        return articleRepository.save(article);
    }

    public void supprimer(Long id) {
        trouver(id);
        articleRepository.delete(id);
    }

    private void remplir(Article article, String titre, String contenu, boolean publie,
                         Long categorieId, List<Long> motCleIds) {
        article.setTitre(titre == null ? "" : titre.trim());
        article.setContenu(contenu == null ? "" : contenu.trim());
        article.setPublie(publie);

        Set<ConstraintViolation<Article>> erreurs = VALIDATOR.validate(article);
        if (!erreurs.isEmpty()) {
            throw new BusinessException(erreurs.iterator().next().getMessage());
        }

        if (categorieId == null) {
            throw new BusinessException("La catégorie est obligatoire.");
        }
        Categorie categorie = categorieRepository.findById(categorieId);
        if (categorie == null) {
            throw new BusinessException("Catégorie introuvable.");
        }
        article.setCategorie(categorie);

        Set<MotCle> motsCles = new HashSet<>();
        for (Long motCleId : motCleIds) {
            MotCle motCle = motCleRepository.findById(motCleId);
            if (motCle == null) {
                throw new BusinessException("Mot-clé introuvable.");
            }
            motsCles.add(motCle);
        }
        article.setMotsCles(motsCles);
    }
}