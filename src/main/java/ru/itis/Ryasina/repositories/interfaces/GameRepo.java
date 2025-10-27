package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Game;

import java.sql.SQLException;
import java.util.List;

public interface GameRepo extends Repo<Game> {
    List<Game> getAllGames() throws SQLException;
    void updateGame(Game game) throws SQLException;
}
