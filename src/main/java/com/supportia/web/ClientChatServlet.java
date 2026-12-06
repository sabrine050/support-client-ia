package com.supportia.web;

import com.supportia.security.SessionUtilisateur;
import com.supportia.service.BusinessException;
import com.supportia.service.ChatbotService;
import com.supportia.service.ConversationService;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/client/chat")
public class ClientChatServlet extends HttpServlet {

    @EJB
    private ConversationService conversationService;

    @EJB
    private ChatbotService chatbotService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        transfererMessages(req);
        afficher(req, resp, lireId(req.getParameter("id")));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Long id = lireId(req.getParameter("id"));
        String texte = req.getParameter("texte");

        try {
            chatbotService.envoyerQuestion(id, SessionUtilisateur.id(session), texte);
            resp.sendRedirect(req.getContextPath() + "/client/chat?id=" + id);

        } catch (BusinessException e) {
            // On réaffiche la page avec le texte saisi
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("texteSaisi", texte);
            afficher(req, resp, id);

        } catch (EJBException e) {
            // Conflit de version (un agent a modifié la conversation en même temps)
            req.setAttribute("erreur", "La conversation vient d'être modifiée. Réessayez.");
            req.setAttribute("texteSaisi", texte);
            afficher(req, resp, id);
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, Long id)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        Long clientId = SessionUtilisateur.id(session);
        try {
            req.setAttribute("conversation", conversationService.trouverPourClient(id, clientId));
            req.setAttribute("messages", conversationService.messagesPourClient(id, clientId));
        } catch (BusinessException e) {
            session.setAttribute("erreur", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/client/conversations");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/chat.jsp").forward(req, resp);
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

    private Long lireId(String valeur) {
        try {
            return valeur == null ? null : Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}