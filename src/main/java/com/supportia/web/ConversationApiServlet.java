package com.supportia.web;

import com.supportia.model.Conversation;
import com.supportia.model.Role;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Routes JSON sur les conversations. Une seule servlet pour tout /api/conversations/*. */
@WebServlet("/api/conversations/*")
public class ConversationApiServlet extends HttpServlet {

    private static final Pattern TRANSFERT = Pattern.compile("^/(\\d+)/transfert$");

    @EJB
    private ConversationService conversationService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String chemin = req.getPathInfo() == null ? "" : req.getPathInfo();
        Matcher transfert = TRANSFERT.matcher(chemin);
        if (transfert.matches()) {
            transferer(req, resp, Long.valueOf(transfert.group(1)));
            return;
        }
        erreur(resp, HttpServletResponse.SC_NOT_FOUND, "Route inconnue.");
    }

    private void transferer(HttpServletRequest req, HttpServletResponse resp, Long conversationId)
            throws IOException {

        HttpSession session = req.getSession(false);
        if (SessionUtilisateur.role(session) != Role.CLIENT) {
            erreur(resp, HttpServletResponse.SC_FORBIDDEN, "Réservé aux clients.");
            return;
        }
        Long clientId = SessionUtilisateur.id(session);

        try {
            // La conversation doit exister ET appartenir au client connecté
            conversationService.trouverPourClient(conversationId, clientId);
        } catch (BusinessException e) {
            erreur(resp, HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        }

        try {
            Conversation conversation = conversationService.transferer(conversationId, clientId);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"conversationId\":" + conversation.getId()
                    + ",\"statut\":\"" + conversation.getStatut().name() + "\"}");
        } catch (BusinessException e) {
            erreur(resp, HttpServletResponse.SC_CONFLICT, e.getMessage());
        } catch (EJBException e) {
            erreur(resp, HttpServletResponse.SC_CONFLICT,
                    "La conversation vient d'être modifiée. Réessayez.");
        }
    }

    private void erreur(HttpServletResponse resp, int code, String message) throws IOException {
        resp.setStatus(code);
        String protege = message.replace("\\", "\\\\").replace("\"", "\\\"");
        resp.getWriter().write("{\"erreur\":\"" + protege + "\"}");
    }
}