package com.supportia.web;

import com.supportia.model.Conversation;
import com.supportia.security.SessionUtilisateur;
import com.supportia.service.BusinessException;
import com.supportia.service.ConversationService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/client/conversations")
public class ClientConversationsServlet extends HttpServlet {

    @EJB
    private ConversationService conversationService;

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
        req.setAttribute("conversations",
                conversationService.listerPourClient(SessionUtilisateur.id(session)));
        req.getRequestDispatcher("/WEB-INF/views/conversations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        try {
            Conversation conversation = conversationService.demarrer(SessionUtilisateur.id(session));
            resp.sendRedirect(req.getContextPath() + "/client/chat?id=" + conversation.getId());
        } catch (BusinessException e) {
            session.setAttribute("erreur", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/client/conversations");
        }
    }
}