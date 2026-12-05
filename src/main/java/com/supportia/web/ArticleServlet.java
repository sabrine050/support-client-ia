package com.supportia.web;

import com.supportia.model.Article;
import com.supportia.model.MotCle;
import com.supportia.security.SessionUtilisateur;
import com.supportia.service.ArticleService;
import com.supportia.service.BusinessException;
import com.supportia.service.CategorieService;
import com.supportia.service.MotCleService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet("/admin/articles")
public class ArticleServlet extends HttpServlet {

    @EJB
    private ArticleService articleService;

    @EJB
    private MotCleService motCleService;

    @EJB
    private CategorieService categorieService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        transfererMessages(req);

        Article edite = null;
        Set<Long> selection = new HashSet<>();
        String edit = req.getParameter("edit");
        if (edit != null) {
            try {
                edite = articleService.trouver(Long.valueOf(edit));
                for (MotCle motCle : edite.getMotsCles()) {
                    selection.add(motCle.getId());
                }
                if (edite.getCategorie() != null) {
                    req.setAttribute("categorieChoisie", edite.getCategorie().getId());
                }
            } catch (BusinessException | NumberFormatException e) {
                req.setAttribute("erreur", "Article introuvable.");
            }
        }
        afficher(req, resp, edite, selection);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        String titre = req.getParameter("titre");
        String contenu = req.getParameter("contenu");
        boolean publie = "on".equals(req.getParameter("publie"));
        List<Long> motCleIds = lireIds(req.getParameterValues("motCleIds"));
        Long categorieId = lireId(req.getParameter("categorieId"));
        Long auteurId = SessionUtilisateur.id(session);

        try {
            if ("creer".equals(action)) {
                articleService.creer(titre, contenu, publie, categorieId, auteurId, motCleIds);
                session.setAttribute("message", "Article ajouté.");
            } else if ("modifier".equals(action)) {
                articleService.modifier(Long.valueOf(req.getParameter("id")),
                        titre, contenu, publie, categorieId, motCleIds);
                session.setAttribute("message", "Article modifié.");
            } else if ("supprimer".equals(action)) {
                articleService.supprimer(Long.valueOf(req.getParameter("id")));
                session.setAttribute("message", "Article supprimé.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/articles");

        } catch (BusinessException | NumberFormatException e) {
            String message = (e instanceof BusinessException)
                    ? e.getMessage() : "Identifiant invalide.";

            if ("creer".equals(action) || "modifier".equals(action)) {
                // On réaffiche le formulaire avec ce que l'utilisateur a saisi
                Article brouillon = new Article();
                brouillon.setId(lireId(req.getParameter("id")));
                brouillon.setTitre(titre);
                brouillon.setContenu(contenu);
                brouillon.setPublie(publie);
                req.setAttribute("erreur", message);
                req.setAttribute("categorieChoisie", categorieId);
                afficher(req, resp, brouillon, new HashSet<>(motCleIds));
            } else {
                session.setAttribute("erreur", message);
                resp.sendRedirect(req.getContextPath() + "/admin/articles");
            }
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp,
                          Article edite, Set<Long> selection)
            throws ServletException, IOException {

        String q = req.getParameter("q");
        req.setAttribute("q", q == null ? "" : q);
        req.setAttribute("articles", articleService.lister(q));
        req.setAttribute("motsCles", motCleService.lister());
        req.setAttribute("categories", categorieService.lister());
        req.setAttribute("articleEdite", edite);
        req.setAttribute("selection", selection);
        req.getRequestDispatcher("/WEB-INF/views/articles.jsp").forward(req, resp);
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

    private List<Long> lireIds(String[] valeurs) {
        List<Long> ids = new ArrayList<>();
        if (valeurs != null) {
            for (String valeur : valeurs) {
                Long id = lireId(valeur);
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        return ids;
    }

    private Long lireId(String valeur) {
        try {
            return valeur == null ? null : Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}