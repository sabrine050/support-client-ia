package com.supportia.service;

import com.supportia.model.Role;
import com.supportia.model.Utilisateur;
import com.supportia.repository.UtilisateurRepository;
import com.supportia.security.MotDePasse;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import java.util.Set;

@Stateless
public class UtilisateurService {

    private static final Validator VALIDATOR =
            Validation.buildDefaultValidatorFactory().getValidator();

    @EJB
    private UtilisateurRepository utilisateurRepository;

    public List<Utilisateur> lister() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur trouver(Long id) {
        Utilisateur utilisateur = id == null ? null : utilisateurRepository.findById(id);
        if (utilisateur == null) {
            throw new BusinessException("Utilisateur introuvable.");
        }
        return utilisateur;
    }

    public boolean emailExiste(String email) {
        return email != null && utilisateurRepository.findByEmail(email.trim()) != null;
    }

    public boolean estActif(Long id) {
        Utilisateur utilisateur = id == null ? null : utilisateurRepository.findById(id);
        return utilisateur != null && utilisateur.isActif();
    }

    /** Inscription publique : le compte créé est toujours un CLIENT. */
    public Utilisateur inscrire(String nom, String email, String motDePasse, String confirmation) {
        if (motDePasse == null || !motDePasse.equals(confirmation)) {
            throw new BusinessException("Les deux mots de passe ne correspondent pas.");
        }
        return creer(nom, email, motDePasse, Role.CLIENT);
    }

    public Utilisateur creer(String nom, String email, String motDePasse, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        remplir(utilisateur, nom, email, role);
        definirMotDePasse(utilisateur, motDePasse);
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur modifier(Long id, String nom, String email, Role role, boolean actif,
                                String nouveauMotDePasse, Long acteurId) {
        Utilisateur utilisateur = trouver(id);

        // Un administrateur ne peut pas se couper lui-même l'accès
        if (id.equals(acteurId)) {
            if (!actif) {
                throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte.");
            }
            if (role != utilisateur.getRole()) {
                throw new BusinessException("Vous ne pouvez pas changer votre propre rôle.");
            }
        }

        remplir(utilisateur, nom, email, role);
        utilisateur.setActif(actif);
        if (nouveauMotDePasse != null && !nouveauMotDePasse.isEmpty()) {
            definirMotDePasse(utilisateur, nouveauMotDePasse);
        }
        return utilisateurRepository.save(utilisateur);
    }

    public void supprimer(Long id, Long acteurId) {
        trouver(id);
        if (id.equals(acteurId)) {
            throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte.");
        }
        if (utilisateurRepository.compterArticles(id) > 0
                || utilisateurRepository.compterConversations(id) > 0) {
            throw new BusinessException("Impossible de supprimer : cet utilisateur a des articles "
                    + "ou des conversations. Désactivez son compte à la place.");
        }
        utilisateurRepository.delete(id);
    }

    /** Vérifie les identifiants. Message volontairement identique si l'email ou le mot de passe est faux. */
    public Utilisateur authentifier(String email, String motDePasse) {
        Utilisateur utilisateur = (email == null || email.isBlank())
                ? null : utilisateurRepository.findByEmail(email.trim());
        if (utilisateur == null || motDePasse == null
                || !MotDePasse.verifier(motDePasse, utilisateur.getMotDePasseHash())) {
            throw new BusinessException("Email ou mot de passe incorrect.");
        }
        if (!utilisateur.isActif()) {
            throw new BusinessException("Ce compte est désactivé.");
        }
        return utilisateur;
    }

    private void remplir(Utilisateur utilisateur, String nom, String email, Role role) {
        String emailNormalise = email == null ? "" : email.trim().toLowerCase();

        // Unicité vérifiée AVANT de modifier l'entité (sinon Hibernate l'enregistrerait avant la requête)
        if (!emailNormalise.isEmpty()) {
            Utilisateur existant = utilisateurRepository.findByEmail(emailNormalise);
            if (existant != null && !existant.getId().equals(utilisateur.getId())) {
                throw new BusinessException("Cet email est déjà utilisé.");
            }
        }
        if (role == null) {
            throw new BusinessException("Le rôle est obligatoire.");
        }

        utilisateur.setNom(nom == null ? "" : nom.trim());
        utilisateur.setEmail(emailNormalise);
        utilisateur.setRole(role);

        Set<ConstraintViolation<Utilisateur>> erreurs = VALIDATOR.validate(utilisateur);
        if (!erreurs.isEmpty()) {
            throw new BusinessException(erreurs.iterator().next().getMessage());
        }
    }

    private void definirMotDePasse(Utilisateur utilisateur, String motDePasse) {
        if (!MotDePasse.estValide(motDePasse)) {
            throw new BusinessException(MotDePasse.REGLE);
        }
        utilisateur.setMotDePasseHash(MotDePasse.hasher(motDePasse));
    }
}