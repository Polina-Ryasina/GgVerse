package ru.itis.Ryasina.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.GameService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/main")
public class MainServlet extends HttpServlet {
    private GameService gameService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {


        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int page = 1;
        try {
            String pageParam = req.getParameter("page");
            if (pageParam != null) page = Integer.parseInt(pageParam);
        } catch (NumberFormatException ignored) {}

        try {
            req.setAttribute("games", gameService.getGamesByPage(page));
            req.setAttribute("pageCount", gameService.getPageCount());
            req.setAttribute("currentPage", page);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при получении списка игр", e);
        }
        req.setAttribute("body", "/WEB-INF/views/main/main.jsp");
        req.setAttribute("pageTitle", "Главная — GgVerse");

        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }
}
