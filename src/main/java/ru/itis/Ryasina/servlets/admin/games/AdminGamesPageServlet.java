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
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.services.interfaces.GenreService;
import ru.itis.Ryasina.util.CloudinaryUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@MultipartConfig
@WebServlet("/admin/games")
public class AdminGamesPageServlet extends HttpServlet {

    private GameService gameService;
    private GenreService genreService;
    private CloudinaryUtil cloudinaryUtil;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
        this.genreService = (GenreService) config.getServletContext().getAttribute("genreService");
        this.cloudinaryUtil = (CloudinaryUtil) config.getServletContext().getAttribute("cloudinaryUtil");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setAttributes(req);
        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String developer = req.getParameter("developer");
        String releaseDateStr = req.getParameter("releaseDate");
        String ratingStr = req.getParameter("rating");

        if (title == null || title.isBlank() ||
                description == null || description.isBlank() ||
                developer == null || developer.isBlank() ||
                releaseDateStr == null || releaseDateStr.isBlank() ||
                ratingStr == null || ratingStr.isBlank()) {

            req.setAttribute("error", "Все поля (кроме обложки) обязательны к заполнению");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            return;
        }

        LocalDate releaseDate = LocalDate.parse(releaseDateStr);
        double rating;
        try {
            rating = Double.parseDouble(ratingStr);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Некорректный формат рейтинга");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            return;
        }

        String coverUrl = null;
        Part coverPart = req.getPart("cover");
        if (coverPart != null && coverPart.getSize() > 0) {
            try (InputStream is = coverPart.getInputStream()) {
                byte[] imageBytes = is.readAllBytes();
                Map uploadResult = cloudinaryUtil.getInstance().uploader().upload(imageBytes, ObjectUtils.emptyMap());
                coverUrl = (String) uploadResult.get("secure_url");
            } catch (Exception e) {
                req.setAttribute("error", "Ошибка при загрузке обложки: " + e.getMessage());
                req.setAttribute("showModal", true);
                setAttributes(req);
                req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
                return;
            }
        }

        try {

            List<Integer> genresIds = new ArrayList<>();

//            if (genresIdsStr != null) {
//                for (String idStr : genresIdsStr) {
//                    try {
//                        genresIds.add(Integer.parseInt(idStr));
//                    } catch (NumberFormatException e) {
//                        System.err.println("Неверный формат ID жанра: " + idStr);
//                    }
//                }
//            }

            Game game = new Game();
            game.setTitle(title);
            game.setDescription(description);
            game.setDeveloper(developer);
            game.setReleaseDate(releaseDate);
            game.setCover(coverUrl);
            game.setRating(rating);

            gameService.addGame(game, genresIds);

            req.setAttribute("showModal", false);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при работе с базой данных", e);
        }
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/games-page.css"
        );
    }

    private List<Game> getGames() {
        try {
            return gameService.getAllGames();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void setAttributes(HttpServletRequest req) {
        req.setAttribute("games", getGames());
        req.setAttribute("allGenres", getAllGenres());
        req.setAttribute("body", "/WEB-INF/views/admin/games-page.jsp");
        req.setAttribute("pageTitle", "Игры — GgVerse");
        req.setAttribute("pageCss", getCssFiles());
    }

    private List<Genre> getAllGenres() {
        try {
            return genreService.getAllGenres();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
