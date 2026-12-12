package com.supportia.web;

import com.supportia.service.StatsAgentsService;
import com.supportia.service.StatsChatbotService;
import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/admin/tableau-de-bord")
public class TableauDeBordServlet extends HttpServlet {

    @EJB
    private StatsChatbotService statsChatbotService;

    @EJB
    private StatsAgentsService statsAgentsService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("statsChatbot", statsChatbotService.calculer());
        req.setAttribute("statsAgents", statsAgentsService.calculer());
        req.getRequestDispatcher("/WEB-INF/views/tableau-de-bord.jsp").forward(req, resp);
    }
}