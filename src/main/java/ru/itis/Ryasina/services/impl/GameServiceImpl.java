package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.repositories.interfaces.FavouriteRepo;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.repositories.interfaces.ReviewRepo;
import ru.itis.Ryasina.services.interfaces.GameService;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameServiceImpl implements GameService {

    private final GameRepo gameRepo;
    private final ReviewRepo reviewRepo;
    private final FavouriteRepo favouriteRepo;
    private static final int PAGE_SIZE = 6;

    public GameServiceImpl(GameRepo gameRepo, ReviewRepo reviewRepo, FavouriteRepo favouriteRepo) {
        this.gameRepo = gameRepo;
        this.reviewRepo = reviewRepo;
        this.favouriteRepo = favouriteRepo;
    }

    @Override
    public List<Game> getGamesByPage(int page) throws SQLException {
        int offset = (page - 1) * PAGE_SIZE;
        return gameRepo.getGamesByPage(PAGE_SIZE, offset);
    }

    @Override
    public int getPageCount() throws SQLException {
        int total = gameRepo.getTotalGamesCount();
        return (int) Math.ceil((double) total / PAGE_SIZE);
    }

    @Override
    public Game getGameById(int id) throws SQLException {
        return gameRepo.findById(id);
    }

    @Override
    public List<Genre> getGenresByGame(int id) throws SQLException {
        return gameRepo.getGenresByGameId(id);
    }

    @Override
    public List<Game> searchGamesPaged(String query, int page) throws SQLException {
        int offset = (page - 1) * PAGE_SIZE;
        return gameRepo.searchGamesPaged(query, PAGE_SIZE, offset);
    }

    @Override
    public int getSearchPageCount(String query) throws SQLException {
        int total = gameRepo.countSearchGames(query);
        return (int) Math.ceil((double) total / PAGE_SIZE);
    }

    @Override
    public List<Game> filterGamesPaged(List<String> genres, String releaseSort, String ratingSort, int page) throws SQLException {
        int offset = (page - 1) * PAGE_SIZE;
        return gameRepo.filterGamesPaged(genres, releaseSort, ratingSort, PAGE_SIZE, offset);
    }

    @Override
    public int getFilterPageCount(List<String> genres, String releaseSort, String ratingSort) throws SQLException {
        int total = gameRepo.countFilteredGames(genres, releaseSort, ratingSort);
        return (int) Math.ceil((double) total / PAGE_SIZE);
    }

    @Override
    public List<Game> getRecommendedGamesByUserFavourites(int userId, int limit) throws SQLException {

        List<Favourite> favourites = favouriteRepo.getAllFavouritesByUserId(userId);
        if (favourites.isEmpty()) return List.of();
        List<Integer> favouriteGameIds = favourites.stream().map(Favourite::getGameId).toList();
        Map<String, Integer> genreFrequency = new HashMap<>();
        for (int gameId : favouriteGameIds) {
            for (Genre genre : gameRepo.getGenresByGameId(gameId)) {
                genreFrequency.put(genre.getName(),
                        genreFrequency.getOrDefault(genre.getName(), 0) + 1);
            }
        }
        if (genreFrequency.isEmpty()) return List.of();
        List<String> topGenres = genreFrequency.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .map(Map.Entry::getKey)
                .toList();
        return gameRepo.getRecommendedGamesByGenres(topGenres, favouriteGameIds, limit);
    }

    @Override
    public void addGame(Game game, List<Integer> genreIds) throws SQLException {
        gameRepo.create(game);
        if (genreIds != null && !genreIds.isEmpty()) {
            for (Integer genreId : genreIds) {
                gameRepo.addGenreToGame(game.getId(), genreId);
            }
        }
    }

    @Override
    public List<Game> getAllGames() throws SQLException {
        return gameRepo.getAllGames();
    }

    @Override
    public void deleteGame(int id) throws SQLException {
        gameRepo.delete(id);
    }

    @Override
    public void updateGame(Game game) throws SQLException {
        if (game == null || game.getId() == 0) {
            throw new IllegalArgumentException("Невозможно обновить игру: объект игры пустой или ID не указан");
        }
        gameRepo.updateGame(game);
    }

}
