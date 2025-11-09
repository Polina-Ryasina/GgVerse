package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.models.Game;

import java.sql.SQLException;
import java.util.List;

public interface GameService {
    List<Game> getGamesByPage(int page) throws SQLException;
    int getPageCount() throws SQLException;
}
