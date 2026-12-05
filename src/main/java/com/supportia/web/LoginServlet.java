package com.supportia.web;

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

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @EJB
    private UtilisateurService utilisateurService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (SessionUtilisateur.role(session) != null) {
            resp.sendRedirect(req.getContextPath()
                    + SessionUtilisateur.accueil(SessionUtilisateur.role(session)));
            return;
        }
        if (session != null && session.getAttribute("message") != null) {
            req.setAttribute("message", session.getAttribute("message"));
            session.removeAttribute("message");
        }
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");

        try {
            Utilisateur utilisateur = utilisateurService.authentifier(email, motDePasse);
            SessionUtilisateur.ouvrir(req, utilisateur);
            resp.sendRedirect(req.getContextPath()
                    + SessionUtilisateur.accueil(utilisateur.getRole()));
        } catch (BusinessException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
        }
    }
}