package ru.itis.Ryasina.servlets.profile;

import com.google.gson.Gson;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.FavouriteService;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.services.interfaces.ReviewService;
import ru.itis.Ryasina.services.interfaces.UserService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.*;


@WebServlet(name = "ProfileServlet", urlPatterns = "/profile")
public class ProfileServlet extends HttpServlet {

    private UserService userService;
    private FavouriteService favouriteService;
    private GameService gameService;
    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
        this.favouriteService = (FavouriteService) config.getServletContext().getAttribute("favouriteService");
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String userIdParam = req.getParameter("id");

        if (userIdParam == null || userIdParam.isBlank()) {
            req.setAttribute("body", "/WEB-INF/views/main/main-page.jsp");
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        }

        try {
            int userId = Integer.parseInt(userIdParam);
            User user = userService.getUserById(userId);

            if (user == null) {
                req.setAttribute("body", "/WEB-INF/views/main/main-page.jsp");
                req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            }

            req.setAttribute("userProfile", user);

            List<Favourite> allFavourites = favouriteService.getFavouritesByUserId(userId).stream()
                    .sorted(Comparator.comparing(Favourite::getAddedAt).reversed()).toList();
            ;


            List<Game> favouriteGames = allFavourites.stream()
                    .map(f -> {
                        try {
                            return gameService.getGameById(f.getGameId());
                        } catch (SQLException e) {
                            throw new RuntimeException(e);
                        }
                    }).toList();

            List<Game> lastFavourites = favouriteGames.stream()
                    .limit(3)
                    .toList();

            List<Favourite> favourites = favouriteService.getFavouritesByUserId(user.getId());

            List<ReviewWithUser> reviews = reviewService.getReviewsWithUserByUserId(user.getId()).stream()
                    .sorted(Comparator.comparing(ReviewWithUser::getCreatedAt).reversed())
                    .limit(5)
                    .toList();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            for (ReviewWithUser review : reviews) {
                review.setFormattedDate(review.getCreatedAt().format(formatter));
            }


            List<Map<String, Object>> jsonList = new ArrayList<>();
            for (Game game : favouriteGames) {
                Map<String, Object> map = new HashMap<>();
                map.put("id", game.getId());
                map.put("gameTitle", game.getTitle());
                map.put("cover", game.getCover());
                map.put("gameRating", game.getRating());
                jsonList.add(map);
            }

            Gson gson = new Gson();
            String allGamesJson = gson.toJson(jsonList);

            List<Game> recommendedGames = gameService.getRecommendedGamesByUserFavourites(userId, 3);
            req.setAttribute("recommendedGames", recommendedGames);

            req.setAttribute("allGamesJson", allGamesJson);
            req.setAttribute("games", lastFavourites);
            req.setAttribute("favouriteGames", favouriteGames);
            req.setAttribute("gamesAmount", allFavourites.size());
            req.setAttribute("favourites", favourites);
            req.setAttribute("reviews", reviews);
            req.setAttribute("pageCss", getCssFiles());
            req.setAttribute("pageTitle", user.getNickname() + " — GgVerse");
            req.setAttribute("showGameName", true);

            req.setAttribute("body", "/WEB-INF/views/profile/profile-page.jsp");
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении данных пользователя из базы", e);
        }
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-items/game-card.css",
                "page-styles/profile-page.css",
                "page-items/review.css",
                "page-items/show-more-games.css"
        );
    }
}

