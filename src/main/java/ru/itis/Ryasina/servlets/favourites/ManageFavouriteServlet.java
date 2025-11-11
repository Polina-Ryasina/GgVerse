package ru.itis.Ryasina.servlets.favourites;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.FavouriteService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

@WebServlet("/favourite")
public class ManageFavouriteServlet extends HttpServlet {

    private FavouriteService favouriteService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        favouriteService = (FavouriteService) config.getServletContext().getAttribute("favouriteService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("user");
        if (currentUser == null) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String gameIdParam = req.getParameter("gameId");
        String action = req.getParameter("action");
        if (gameIdParam == null || gameIdParam.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        int gameId;
        try {
            gameId = Integer.parseInt(gameIdParam);
        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try {
            if (action.equals("add")) {
                favouriteService.addFavourite(new Favourite(currentUser.getId(), gameId, LocalDateTime.now()));
            } else if (action.equals("remove")) {
                favouriteService.removeFavourite(currentUser.getId(), gameId);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при добавлении в избранное", e);
        }
    }

}
