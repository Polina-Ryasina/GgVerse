package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Favourite;

import java.util.List;
import java.util.Optional;

public interface FavouriteRepo {
    List<Favourite> getAllFavouritesByUserId(int userId);
    Favourite findByUserIdAndGameId(int userId, int gameId);
    void delete(int userId, int gameId);
    void create(Favourite favourite);

}
