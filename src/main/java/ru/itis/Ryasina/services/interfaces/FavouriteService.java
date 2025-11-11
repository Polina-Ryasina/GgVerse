package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.models.Favourite;

import java.sql.SQLException;
import java.util.List;

public interface FavouriteService {
    List<Favourite> getFavouritesByUserId(int userId) throws SQLException;
    void addFavourite(Favourite favourite) throws SQLException;
    void removeFavourite(int userId, int gameId) throws SQLException;
}
