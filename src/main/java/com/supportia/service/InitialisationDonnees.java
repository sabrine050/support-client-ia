package com.supportia.service;

import com.supportia.model.Role;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Au démarrage : crée les comptes de test et les catégories s'ils n'existent pas. */
@Singleton
@Startup
public class InitialisationDonnees {

    private static final Logger LOG = Logger.getLogger(InitialisationDonnees.class.getName());

    @EJB
    private UtilisateurService utilisateurService;

    @EJB
    private CategorieService categorieService;

    @PostConstruct
    public void initialiser() {
        try {
            creerCompte("Administrateur", "admin@support.test", "Admin2026!", Role.ADMIN);
            creerCompte("Agent Démo", "agent@support.test", "Agent2026!", Role.AGENT);
            creerCompte("Client Démo", "client@support.test", "Client2026!", Role.CLIENT);

            if (categorieService.lister().isEmpty()) {
                categorieService.creer("Livraison", "Suivi et délais de livraison");
                categorieService.creer("Paiement", "Moyens de paiement et facturation");
                categorieService.creer("Compte", "Connexion et gestion du compte");
                categorieService.creer("Retours", "Retours et remboursements");
            }
        } catch (BusinessException e) {
            LOG.log(Level.WARNING, "Initialisation des données : {0}", e.getMessage());
        }
    }

    private void creerCompte(String nom, String email, String motDePasse, Role role) {
        if (!utilisateurService.emailExiste(email)) {
            utilisateurService.creer(nom, email, motDePasse, role);
        }
    }
}