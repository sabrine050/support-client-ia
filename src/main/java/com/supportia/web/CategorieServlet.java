package com.supportia.web;

import com.supportia.model.Categorie;
import com.supportia.service.BusinessException;
import com.supportia.service.CategorieService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin/categories")
public class CategorieServlet extends HttpServlet {

    @EJB
    private CategorieService categorieService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        transfererMessages(req);

        Categorie edite = null;
        String edit = req.getParameter("edit");
        if (edit != null) {
            try {
                edite = categorieService.trouver(Long.valueOf(edit));
            } catch (BusinessException | NumberFormatException e) {
                req.setAttribute("erreur", "Catégorie introuvable.");
            }
        }
        afficher(req, resp, edite);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");

        try {
            if ("creer".equals(action)) {
                categorieService.creer(nom, description);
                session.setAttribute("message", "Catégorie ajoutée.");
            } else if ("modifier".equals(action)) {
                categorieService.modifier(Long.valueOf(req.getParameter("id")), nom, description);
                session.setAttribute("message", "Catégorie modifiée.");
            } else if ("supprimer".equals(action)) {
                categorieService.supprimer(Long.valueOf(req.getParameter("id")));
                session.setAttribute("message", "Catégorie supprimée.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/categories");

        } catch (BusinessException | NumberFormatException e) {
            String message = (e instanceof BusinessException)
                    ? e.getMessage() : "Identifiant invalide.";

            if ("creer".equals(action) || "modifier".equals(action)) {
                Categorie brouillon = new Categorie();
                brouillon.setNom(nom);
                brouillon.setDescription(description);
                try {
                    brouillon.setId(Long.valueOf(req.getParameter("id")));
                } catch (NumberFormatException ignore) {
                    // création : pas d'identifiant
                }
                req.setAttribute("erreur", message);
                afficher(req, resp, brouillon);
            } else {
                session.setAttribute("erreur", message);
                resp.sendRedirect(req.getContextPath() + "/admin/categories");
            }
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, Categorie edite)
            throws ServletException, IOException {
        req.setAttribute("categories", categorieService.lister());
        req.setAttribute("categorieEditee", edite);
        req.getRequestDispatcher("/WEB-INF/views/categories.jsp").forward(req, resp);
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