package com.supportia.security;

import com.supportia.model.Role;
import com.supportia.model.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Lecture et écriture de l'utilisateur connecté dans la session. */
public final class SessionUtilisateur {

    public static final String ID = "utilisateurId";
    public static final String NOM = "utilisateurNom";
    public static final String ROLE = "utilisateurRole";

    private SessionUtilisateur() {}

    public static void ouvrir(HttpServletRequest req, Utilisateur utilisateur) {
        req.getSession(true);
        req.changeSessionId(); // évite la fixation de session
        HttpSession session = req.getSession();
        session.setAttribute(ID, utilisateur.getId());
        session.setAttribute(NOM, utilisateur.getNom());
        session.setAttribute(ROLE, utilisateur.getRole());
    }

    public static Long id(HttpSession session) {
        return session == null ? null : (Long) session.getAttribute(ID);
    }

    public static Role role(HttpSession session) {
        return session == null ? null : (Role) session.getAttribute(ROLE);
    }

    /** Page d'accueil de chaque rôle (relative au contexte). */
    public static String accueil(Role role) {
        switch (role) {
            case ADMIN: return "/admin/articles";
            case AGENT: return "/agent/conversations";
            default:    return "/client/conversations";
        }
    }
}