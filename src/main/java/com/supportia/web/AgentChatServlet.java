package com.supportia.web;

import com.supportia.security.SessionUtilisateur;
import com.supportia.service.AgentService;
import com.supportia.service.BusinessException;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/agent/chat")
public class AgentChatServlet extends HttpServlet {

    @EJB
    private AgentService agentService;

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
        afficher(req, resp, lireId(req.getParameter("id")));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        Long agentId = SessionUtilisateur.id(session);
        Long id = lireId(req.getParameter("id"));
        String action = req.getParameter("action");

        try {
            if ("repondre".equals(action)) {
                // Repli quand le WebSocket n'est pas disponible
                agentService.repondre(id, agentId, req.getParameter("texte"));
                resp.sendRedirect(req.getContextPath() + "/agent/chat?id=" + id);
                return;
            }
            if ("cloturer".equals(action)) {
                agentService.cloturer(id, agentId);
                session.setAttribute("message", "Conversation clôturée.");
                resp.sendRedirect(req.getContextPath() + "/agent/conversations");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/agent/conversations");

        } catch (BusinessException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("texteSaisi", req.getParameter("texte"));
            afficher(req, resp, id);
        } catch (EJBException e) {
            req.setAttribute("erreur", "La conversation vient d'être modifiée. Réessayez.");
            req.setAttribute("texteSaisi", req.getParameter("texte"));
            afficher(req, resp, id);
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp, Long id)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Long agentId = SessionUtilisateur.id(session);
        try {
            req.setAttribute("conversation", agentService.trouverPourAgent(id, agentId));
            req.setAttribute("messages", agentService.messagesPourAgent(id, agentId));
        } catch (BusinessException e) {
            session.setAttribute("erreur", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/agent/conversations");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/agent-chat.jsp").forward(req, resp);
    }

    private Long lireId(String valeur) {
        try {
            return valeur == null ? null : Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}