package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Favourite;

import java.sql.SQLException;
import java.util.List;

public interface FavouriteRepo {
    List<Favourite> getAllFavouritesByUserId(int userId) throws SQLException;
    Favourite findByUserIdAndGameId(int userId, int gameId) throws SQLException;
    void delete(int userId, int gameId) throws SQLException;
    void create(Favourite favourite) throws SQLException;

}
