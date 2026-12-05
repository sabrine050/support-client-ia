package com.supportia.security;

import com.supportia.model.Role;
import com.supportia.service.UtilisateurService;
import jakarta.ejb.EJB;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Contrôle d'accès : authentification puis rôle selon le préfixe de l'URL. */
@WebFilter("/*")
public class SecurityFilter implements Filter {

    @EJB
    private UtilisateurService utilisateurService;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String chemin = req.getRequestURI().substring(req.getContextPath().length());

        if (estPublic(chemin)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Long id = SessionUtilisateur.id(session);
        Role role = SessionUtilisateur.role(session);

        // Non connecté, ou compte supprimé / désactivé depuis la connexion
        if (id == null || role == null || !utilisateurService.estActif(id)) {
            if (session != null) {
                session.invalidate();
            }
            if (sousChemin(chemin, "/api")) {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }

        if (!autorise(chemin, role)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean estPublic(String chemin) {
        return chemin.isEmpty() || chemin.equals("/") || chemin.equals("/index.jsp")
                || chemin.equals("/login") || chemin.equals("/inscription")
                || sousChemin(chemin, "/static");
    }

    private boolean autorise(String chemin, Role role) {
        if (sousChemin(chemin, "/admin")) {
            return role == Role.ADMIN;
        }
        if (sousChemin(chemin, "/agent")) {
            return role == Role.AGENT;
        }
        if (sousChemin(chemin, "/client")) {
            return role == Role.CLIENT;
        }
        return true; // /api/... : contrôlé route par route, /deconnexion : tout utilisateur connecté
    }

    private boolean sousChemin(String chemin, String prefixe) {
        return chemin.equals(prefixe) || chemin.startsWith(prefixe + "/");
    }
}