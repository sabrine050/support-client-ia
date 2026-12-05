package com.supportia.web;

import com.supportia.service.BusinessException;
import com.supportia.service.UtilisateurService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/inscription")
public class InscriptionServlet extends HttpServlet {

    @EJB
    private UtilisateurService utilisateurService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/inscription.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String nom = req.getParameter("nom");
        String email = req.getParameter("email");

        try {
            utilisateurService.inscrire(nom, email,
                    req.getParameter("motDePasse"), req.getParameter("confirmation"));
            req.getSession().setAttribute("message", "Compte créé. Vous pouvez vous connecter.");
            resp.sendRedirect(req.getContextPath() + "/login");
        } catch (BusinessException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("nom", nom);
            req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/views/inscription.jsp").forward(req, resp);
        }
    }
}