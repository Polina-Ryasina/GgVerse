package ru.itis.Ryasina.servlets.admin.games;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.services.interfaces.GameService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/games/delete")
public class DeleteGameServlet extends HttpServlet {

    private GameService gameService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                int gameId = Integer.parseInt(idParam);
                gameService.deleteGame(gameId);
            } catch (NumberFormatException | SQLException e) {
                e.printStackTrace();
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/games");
    }
}
