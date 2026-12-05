package com.supportia.web;

import com.supportia.model.Article;
import com.supportia.service.ArticleService;
import com.supportia.service.RechercheTexte;
import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/admin/test-recherche")
public class TestRechercheServlet extends HttpServlet {

    @EJB
    private ArticleService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        String question = req.getParameter("q");
        if (question == null) {
            out.println("Ajoutez ?q=votre question à l'adresse.");
            return;
        }
        out.println("Question : " + question);
        out.println("Termes retenus : " + RechercheTexte.extraireTermes(question));
        out.println("Articles trouvés :");
        for (Article article : service.trouverPourQuestion(question)) {
            out.println(" - " + article.getTitre());
        }
    }
}