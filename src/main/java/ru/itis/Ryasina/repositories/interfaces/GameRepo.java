package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Game;

import java.util.List;

public interface GameRepo extends Repo<Game> {
    List<Game> getAllGames();
    void updateGame(Game game);
}
