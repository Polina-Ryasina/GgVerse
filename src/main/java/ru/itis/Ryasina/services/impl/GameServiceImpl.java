package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.repositories.interfaces.ReviewRepo;
import ru.itis.Ryasina.services.interfaces.GameService;

import java.sql.SQLException;
import java.util.List;

public class GameServiceImpl implements GameService {

    private final GameRepo gameRepo;
    private final ReviewRepo reviewRepo;
    private static final int PAGE_SIZE = 6;

    public GameServiceImpl(GameRepo gameRepo, ReviewRepo reviewRepo) {
        this.gameRepo = gameRepo;
        this.reviewRepo = reviewRepo;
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
    public List<Review> getCommentsByGame(int id) throws SQLException {
        return reviewRepo.getReviewsByGameId(id);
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

}
