package ru.itis.Ryasina.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.FavouriteService;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.services.interfaces.GenreService;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/game")
public class GamePageServlet extends HttpServlet {

    private GameService gameService;
    private ReviewService reviewService;
    private FavouriteService favouriteService;
    private GenreService genreService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
        this.favouriteService = (FavouriteService) config.getServletContext().getAttribute("favouriteService");
        this.genreService = (GenreService) config.getServletContext().getAttribute("genreService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String gameIdParam = req.getParameter("id");
        if (gameIdParam == null) {
            resp.sendRedirect(req.getContextPath() + "/main");
            return;
        }

        try {
            int gameId = Integer.parseInt(gameIdParam);
            Game game = gameService.getGameById(gameId);
            if (game == null) {
                resp.sendRedirect(req.getContextPath() + "/main");
                return;
            }

            int currentPage = 1;
            String pageParam = req.getParameter("page");
            if (pageParam != null) {
                try {
                    currentPage = Integer.parseInt(pageParam);
                } catch (NumberFormatException ignored) {}
            }

            List<ReviewWithUser> reviews = reviewService.getPagedReviewsWithUserByGameId(gameId, currentPage);
            int reviewPageCount = reviewService.getReviewPagesCount(gameId);


            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            for (ReviewWithUser review : reviews) {
                review.setFormattedDate(review.getCreatedAt().format(formatter));
            }

            List<Favourite> favourites = favouriteService.getFavouritesByUserId(user.getId());
            req.setAttribute("favourites", favourites);
            req.setAttribute("game", game);
            req.setAttribute("genres", gameService.getGenresByGame(gameId));
            req.setAttribute("reviews", reviews);
            req.setAttribute("body", "/WEB-INF/views/main/main-page.jsp");
            req.setAttribute("pageTitle", game.getTitle() + " — GgVerse");
            req.setAttribute("pageCss", getCssFiles());
            req.setAttribute("reviews", reviews);
            req.setAttribute("currentReviewPage", currentPage);
            req.setAttribute("reviewPageCount", reviewPageCount);

            try {
                List<Genre> allGenres = genreService.getAllGenres();
                req.setAttribute("allGenres", allGenres);
            } catch (SQLException e) {
                throw new ServletException("Ошибка при получении списка жанров", e);
            }


            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);

        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Ошибка при получении данных игры", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String gameIdParam = req.getParameter("gameId");
        String ratingParam = req.getParameter("rating");
        String reviewText = req.getParameter("reviewText");

        if (gameIdParam == null || ratingParam == null || reviewText == null || reviewText.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/game?id=" + gameIdParam);
            return;
        }

        try {
            int gameId = Integer.parseInt(gameIdParam);
            int rating = Integer.parseInt(ratingParam);

            if (rating < 1 || rating > 5) {
                resp.sendRedirect(req.getContextPath() + "/game?id=" + gameId);
                return;
            }

            reviewService.addReview(user.getId(), gameId, rating, reviewText);
            resp.sendRedirect(req.getContextPath() + "/game?id=" + gameId);

        } catch (NumberFormatException | SQLException e) {
            throw new ServletException("Ошибка при добавлении комментария", e);
        }
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/main-page.css",
                "page-styles/game-info.css",
                "page-items/game-card.css",
                "page-items/review.css",
                "fragments/searchbar.css",
                "fragments/sidebar.css",
                "fragments/usermenu.css",
                "page-items/filter-menu.css"
        );
    }
}