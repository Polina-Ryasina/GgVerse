package ru.itis.Ryasina.servlets.admin.games;

import com.cloudinary.utils.ObjectUtils;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.util.CloudinaryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

@WebServlet("/admin/games/edit")
@MultipartConfig
public class EditGameServlet extends HttpServlet {

    private GameService gameService;
    private CloudinaryUtil cloudinaryUtil;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
        this.cloudinaryUtil = (CloudinaryUtil) config.getServletContext().getAttribute("cloudinaryUtil");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/admin/games");
            return;
        }

        int gameId = Integer.parseInt(idParam);
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String developer = req.getParameter("developer");
        String releaseDateParam = req.getParameter("releaseDate");
        String ratingParam = req.getParameter("rating");

        if (title == null || title.isBlank() ||
                description == null || description.isBlank() ||
                developer == null || developer.isBlank() ||
                releaseDateParam == null || releaseDateParam.isBlank() ||
                ratingParam == null || ratingParam.isBlank()) {
            req.setAttribute("error", "Все поля (кроме обложки) обязательны к заполнению");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            return;
        }

        try {
            Game game = gameService.getGameById(gameId);
            game.setTitle(title);
            game.setDescription(description);
            game.setDeveloper(developer);
            game.setReleaseDate(releaseDateParam != null && !releaseDateParam.isBlank()
                    ? LocalDate.parse(releaseDateParam)
                    : null);
            game.setRating(ratingParam != null && !ratingParam.isBlank()
                    ? Double.parseDouble(ratingParam)
                    : 0.0);

            Part part = req.getPart("cover");
            if (part != null && part.getSize() > 0) {
                try (InputStream is = part.getInputStream()) {
                    byte[] bytes = is.readAllBytes();
                    Map uploadResult = cloudinaryUtil.getInstance().uploader().upload(bytes, ObjectUtils.emptyMap());
                    game.setCover((String) uploadResult.get("secure_url"));
                }
            }

            gameService.updateGame(game);
            resp.sendRedirect(req.getContextPath() + "/admin/games");

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при работе с базой данных", e);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Некорректный формат числа");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        }
    }

    private void setAttributes(HttpServletRequest req) {
        try {
            req.setAttribute("games", gameService.getAllGames());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        req.setAttribute("body", "/WEB-INF/views/admin/games-page.jsp");
        req.setAttribute("pageTitle", "Игры — GgVerse");
    }
}
