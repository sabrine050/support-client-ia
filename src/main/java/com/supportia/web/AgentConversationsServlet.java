package com.supportia.web;

import com.supportia.model.StatutConversation;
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

@WebServlet("/agent/conversations")
public class AgentConversationsServlet extends HttpServlet {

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
        Long agentId = SessionUtilisateur.id(session);
        req.setAttribute("fileAttente", agentService.fileAttente());
        req.setAttribute("enCours",
                agentService.conversationsDe(agentId, StatutConversation.PRISE_EN_CHARGE));
        req.setAttribute("terminees",
                agentService.conversationsDe(agentId, StatutConversation.CLOSE));
        req.getRequestDispatcher("/WEB-INF/views/agent-conversations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        String id = req.getParameter("id");

        if ("prendre".equals(req.getParameter("action"))) {
            try {
                agentService.prendreEnCharge(Long.valueOf(id), SessionUtilisateur.id(session));
                resp.sendRedirect(req.getContextPath() + "/agent/chat?id=" + id);
                return;
            } catch (BusinessException e) {
                session.setAttribute("erreur", e.getMessage());
            } catch (NumberFormatException e) {
                session.setAttribute("erreur", "Identifiant invalide.");
            } catch (EJBException e) {
                // Conflit de version : un autre agent a validé au même instant
                session.setAttribute("erreur",
                        "Cette conversation vient d'être prise en charge par un autre agent.");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/agent/conversations");
    }
}