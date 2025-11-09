package ru.itis.Ryasina.services.impl;
import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.services.interfaces.GameService;
import java.sql.SQLException;
import java.util.List;

public class GameServiceImpl implements GameService {

    private final GameRepo gameRepo;
    private static final int PAGE_SIZE = 6;

    public GameServiceImpl(GameRepo gameRepo) {
        this.gameRepo = gameRepo;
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
}
