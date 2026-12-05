package com.supportia.service;

import com.supportia.model.Categorie;
import com.supportia.repository.CategorieRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;

@Stateless
public class CategorieService {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @EJB
    private CategorieRepository categorieRepository;

    public List<Categorie> lister() {
        return categorieRepository.findAll();
    }

    public Categorie trouver(Long id) {
        Categorie categorie = id == null ? null : categorieRepository.findById(id);
        if (categorie == null) {
            throw new BusinessException("Catégorie introuvable.");
        }
        return categorie;
    }

    public Categorie creer(String nom, String description) {
        Categorie categorie = new Categorie();
        remplir(categorie, nom, description);
        return categorieRepository.save(categorie);
    }

    public Categorie modifier(Long id, String nom, String description) {
        Categorie categorie = trouver(id);
        remplir(categorie, nom, description);
        return categorieRepository.save(categorie);
    }

    public void supprimer(Long id) {
        trouver(id);
        long nbArticles = categorieRepository.compterArticles(id);
        if (nbArticles > 0) {
            throw new BusinessException("Impossible de supprimer : " + nbArticles
                    + " article(s) utilisent cette catégorie.");
        }
        categorieRepository.delete(id);
    }

    private void remplir(Categorie categorie, String nom, String description) {
        String nomNettoye = nom == null ? "" : nom.trim();

        if (!nomNettoye.isEmpty()) {
            Categorie existante = categorieRepository.findByNom(nomNettoye);
            if (existante != null && !existante.getId().equals(categorie.getId())) {
                throw new BusinessException("Une catégorie porte déjà ce nom.");
            }
        }

        categorie.setNom(nomNettoye);
        categorie.setDescription(description == null || description.isBlank()
                ? null : description.trim());

        Set<ConstraintViolation<Categorie>> erreurs = VALIDATOR.validate(categorie);
        if (!erreurs.isEmpty()) {
            throw new BusinessException(erreurs.iterator().next().getMessage());
        }
    }
}