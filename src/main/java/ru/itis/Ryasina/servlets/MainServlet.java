package ru.itis.Ryasina.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.FavouriteService;
import ru.itis.Ryasina.services.interfaces.GameService;
import ru.itis.Ryasina.services.interfaces.GenreService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/main")
public class MainServlet extends HttpServlet {

    private GameService gameService;
    private FavouriteService favouriteService;
    private GenreService genreService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.gameService = (GameService) config.getServletContext().getAttribute("gameService");
        this.favouriteService = (FavouriteService) config.getServletContext().getAttribute("favouriteService");
        this.genreService = (GenreService) config.getServletContext().getAttribute("genreService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            List<Genre> allGenres = genreService.getAllGenres();
            req.setAttribute("allGenres", allGenres);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при получении списка жанров", e);
        }

        int page = 1;
        try {
            String pageParam = req.getParameter("page");
            if (pageParam != null) page = Integer.parseInt(pageParam);
        } catch (NumberFormatException ignored) {
        }
        String search = req.getParameter("search");
        String releaseSort = req.getParameter("releaseSort");
        String ratingSort = req.getParameter("ratingSort");

        String[] genresArray = req.getParameterValues("genres");
        List<String> genres = (genresArray != null) ? List.of(genresArray) : List.of();

        boolean searchEnabled = search != null && !search.isBlank();
        boolean filtersEnabled =
                !genres.isEmpty()
                        || (releaseSort != null && !releaseSort.isBlank())
                        || (ratingSort != null && !ratingSort.isBlank());

        try {
            List<Game> games;
            int pageCount;

            if (searchEnabled) {
                games = gameService.searchGamesPaged(search, page);
                pageCount = gameService.getSearchPageCount(search);
                req.setAttribute("searchQuery", search);
            } else if (filtersEnabled) {
                games = gameService.filterGamesPaged(genres, releaseSort, ratingSort, page);
                pageCount = gameService.getFilterPageCount(genres, releaseSort, ratingSort);
            } else {
                games = gameService.getGamesByPage(page);
                pageCount = gameService.getPageCount();
            }

            List<Favourite> favourites = favouriteService.getFavouritesByUserId(user.getId());

            req.setAttribute("games", games);
            req.setAttribute("currentPage", page);
            req.setAttribute("pageCount", pageCount);
            req.setAttribute("favourites", favourites);

        } catch (SQLException e) {
            throw new ServletException("Ошибка при получении списка игр", e);
        }

        req.setAttribute("body", "/WEB-INF/views/main/main-page.jsp");
        req.setAttribute("pageTitle", "Главная — GgVerse");
        req.setAttribute("pageCss", getCssFiles());

        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/main-page.css",
                "page-styles/game-info.css",
                "page-items/game-card.css",
                "fragments/searchbar.css",
                "fragments/sidebar.css",
                "fragments/usermenu.css",
                "page-items/filter-menu.css"
        );
    }
}



