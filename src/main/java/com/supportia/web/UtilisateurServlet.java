package com.supportia.web;

import com.supportia.model.Role;
import com.supportia.model.Utilisateur;
import com.supportia.security.SessionUtilisateur;
import com.supportia.service.BusinessException;
import com.supportia.service.UtilisateurService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin/utilisateurs")
public class UtilisateurServlet extends HttpServlet {

    @EJB
    private UtilisateurService utilisateurService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        transfererMessages(req);

        Utilisateur edite = null;
        String edit = req.getParameter("edit");
        if (edit != null) {
            try {
                edite = utilisateurService.trouver(Long.valueOf(edit));
            } catch (BusinessException | NumberFormatException e) {
                req.setAttribute("erreur", "Utilisateur introuvable.");
            }
        }
        afficher(req, resp, edite);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Long acteurId = SessionUtilisateur.id(session);

        String action = req.getParameter("action");
        String nom = req.getParameter("nom");
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");
        Role role = lireRole(req.getParameter("role"));
        boolean actif = "on".equals(req.getParameter("actif"));

        try {
            if ("creer".equals(action)) {
                utilisateurService.creer(nom, email, motDePasse, role);
                session.setAttribute("message", "Utilisateur ajouté.");
            } else if ("modifier".equals(action)) {
                utilisateurService.modifier(Long.valueOf(req.getParameter("id")),
                        nom, email, role, actif, motDePasse, acteurId);
                session.setAttribute("message", "Utilisateur modifié.");
            } else if ("supprimer".equals(action)) {
                utilisateurService.supprimer(Long.valueOf(req.getParameter("id")), acteurId);
                session.setAttribute("message", "Utilisateur supprimé.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/utilisateurs");

        } catch (BusinessException | NumberFormatException e) {
            String message = (e instanceof BusinessException)
                    ? e.getMessage() : "Identifiant invalide.";

            if ("creer".equals(action) || "modifier".equals(action)) {
                // On réaffiche la saisie, jamais le mot de passe
                Utilisateur brouillon = new Utilisateur();
                brouillon.setNom(nom);
                brouillon.setEmail(email);
                brouillon.setRole(role);
                brouillon.setActif("creer".equals(action) || actif);
                try {
                    brouillon.setId(Long.valueOf(req.getParameter("id")));
                } catch (NumberFormatException ignore) {
                    // création : pas d'identifiant
                }
                req.setAttribute("erreur", message);
                afficher(req, resp, brouillon);
            } else {
                session.setAttribute("erreur", message);
                resp.sendRedirect(req.getContextPath() + "/admin/utilisateurs");
            }
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, Utilisateur edite)
            throws ServletException, IOException {
        req.setAttribute("utilisateurs", utilisateurService.lister());
        req.setAttribute("roles", Role.values());
        req.setAttribute("utilisateurEdite", edite);
        req.getRequestDispatcher("/WEB-INF/views/utilisateurs.jsp").forward(req, resp);
    }

    private Role lireRole(String valeur) {
        try {
            return valeur == null ? null : Role.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void transfererMessages(HttpServletRequest req) {
        HttpSession session = req.getSession();
        for (String cle : new String[]{"message", "erreur"}) {
            Object valeur = session.getAttribute(cle);
            if (valeur != null) {
                req.setAttribute(cle, valeur);
                session.removeAttribute(cle);
            }
        }
    }
}