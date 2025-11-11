package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;

import java.sql.SQLException;
import java.util.List;

public interface GameRepo extends Repo<Game> {
    List<Game> getAllGames() throws SQLException;

    void updateGame(Game game) throws SQLException;

    void addGenreToGame(int gameId, int genreId) throws SQLException;

    List<Genre> getGenresByGameId(int gameId) throws SQLException;

    List<Game> getGamesByPage(int limit, int offset) throws SQLException;

    int getTotalGamesCount() throws SQLException;

    List<Game> searchGamesPaged(String query, int limit, int offset) throws SQLException;

    int countSearchGames(String query) throws SQLException;

    List<Game>filterGamesPaged(List<String> genres, String releaseSort, String ratingSort, int limit, int offset) throws SQLException;

    int countFilteredGames(List<String> genres, String releaseSort, String ratingSort) throws SQLException;

    List<Game> getRecommendedGamesByGenres(List<String> genres, List<Integer> excludedIds, int limit) throws SQLException;
}
