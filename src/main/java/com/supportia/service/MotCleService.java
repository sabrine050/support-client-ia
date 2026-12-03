package com.supportia.service;

import com.supportia.model.MotCle;
import com.supportia.repository.MotCleRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;

@Stateless
public class MotCleService {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @EJB
    private MotCleRepository repository;

    public List<MotCle> lister() {
        return repository.findAll();
    }

    public MotCle trouver(Long id) {
        MotCle motCle = repository.findById(id);
        if (motCle == null) {
            throw new BusinessException("Mot-clé introuvable.");
        }
        return motCle;
    }

    public MotCle creer(String libelle) {
        String propre = nettoyer(libelle);
        verifier(propre, null);
        return repository.save(new MotCle(propre));
    }

    public MotCle modifier(Long id, String libelle) {
        MotCle motCle = trouver(id);
        String propre = nettoyer(libelle);
        verifier(propre, id);
        motCle.setLibelle(propre);
        return repository.save(motCle);
    }

    public void supprimer(Long id) {
        trouver(id);
        if (repository.countArticles(id) > 0) {
            throw new BusinessException(
                    "Ce mot-clé est utilisé par des articles : retirez-le d'abord de ces articles.");
        }
        repository.delete(id);
    }

    private String nettoyer(String libelle) {
        return libelle == null ? "" : libelle.trim();
    }

    private void verifier(String libelle, Long idExclu) {
        Set<ConstraintViolation<MotCle>> erreurs = VALIDATOR.validate(new MotCle(libelle));
        if (!erreurs.isEmpty()) {
            throw new BusinessException(erreurs.iterator().next().getMessage());
        }
        for (MotCle existant : repository.findByLibelle(libelle)) {
            if (idExclu == null || !existant.getId().equals(idExclu)) {
                throw new BusinessException("Ce mot-clé existe déjà.");
            }
        }
    }
}