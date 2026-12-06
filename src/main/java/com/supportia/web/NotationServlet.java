package com.supportia.web;

import com.supportia.security.SessionUtilisateur;
import com.supportia.service.BusinessException;
import com.supportia.service.ConversationService;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/client/notation")
public class NotationServlet extends HttpServlet {

    @EJB
    private ConversationService conversationService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        String id = req.getParameter("id");

        try {
            conversationService.noter(
                    Long.valueOf(id),
                    SessionUtilisateur.id(session),
                    Integer.valueOf(req.getParameter("note")));
            session.setAttribute("message", "Merci pour votre note !");
        } catch (BusinessException e) {
            session.setAttribute("erreur", e.getMessage());
        } catch (NumberFormatException e) {
            session.setAttribute("erreur", "Note ou conversation invalide.");
        } catch (EJBException e) {
            session.setAttribute("erreur", "Enregistrement impossible. Réessayez.");
        }
        resp.sendRedirect(req.getContextPath() + "/client/chat?id=" + id);
    }
}