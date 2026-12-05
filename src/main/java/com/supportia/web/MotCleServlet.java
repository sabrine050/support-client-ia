package com.supportia.web;

import com.supportia.service.BusinessException;
import com.supportia.service.MotCleService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/admin/mots-cles")
public class MotCleServlet extends HttpServlet {

    @EJB
    private MotCleService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        for (String cle : new String[]{"message", "erreur"}) {
            Object valeur = session.getAttribute(cle);
            if (valeur != null) {
                req.setAttribute(cle, valeur);
                session.removeAttribute(cle);
            }
        }

        String edit = req.getParameter("edit");
        if (edit != null) {
            try {
                req.setAttribute("motEdite", service.trouver(Long.valueOf(edit)));
            } catch (BusinessException | NumberFormatException e) {
                req.setAttribute("erreur", "Mot-clé introuvable.");
            }
        }

        req.setAttribute("motsCles", service.lister());
        req.getRequestDispatcher("/WEB-INF/views/mots-cles.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("creer".equals(action)) {
                service.creer(req.getParameter("libelle"));
                session.setAttribute("message", "Mot-clé ajouté.");
            } else if ("modifier".equals(action)) {
                service.modifier(Long.valueOf(req.getParameter("id")), req.getParameter("libelle"));
                session.setAttribute("message", "Mot-clé modifié.");
            } else if ("supprimer".equals(action)) {
                service.supprimer(Long.valueOf(req.getParameter("id")));
                session.setAttribute("message", "Mot-clé supprimé.");
            }
        } catch (BusinessException e) {
            session.setAttribute("erreur", e.getMessage());
        } catch (NumberFormatException e) {
            session.setAttribute("erreur", "Identifiant invalide.");
        }

        resp.sendRedirect(req.getContextPath() + "/admin/mots-cles");
    }
}