package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.models.Review;

import java.sql.SQLException;
import java.util.List;

public interface GameService {
    List<Game> getGamesByPage(int page) throws SQLException;

    int getPageCount() throws SQLException;

    Game getGameById(int id) throws SQLException;

    List<Genre> getGenresByGame(int id) throws SQLException;

    List<Game> searchGamesPaged(String query, int page) throws SQLException;

    int getSearchPageCount(String query) throws SQLException;

    List<Game> filterGamesPaged(List<String> genres, String releaseSort, String ratingSort, int page) throws SQLException;

    int getFilterPageCount(List<String> genres, String releaseSort, String ratingSort) throws SQLException;

    List<Game> getRecommendedGamesByUserFavourites(int userId, int limit) throws SQLException;

    void addGame(Game game, List<Integer> genreIds) throws SQLException;

    List<Game> getAllGames() throws SQLException;

    void deleteGame(int id) throws SQLException;

    void updateGame(Game game) throws SQLException;
}
