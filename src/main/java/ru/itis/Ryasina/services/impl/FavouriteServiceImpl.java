package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.repositories.interfaces.FavouriteRepo;
import ru.itis.Ryasina.services.interfaces.FavouriteService;

import java.sql.SQLException;
import java.util.List;

public class FavouriteServiceImpl implements FavouriteService {

    private final FavouriteRepo favouriteRepo;

    public FavouriteServiceImpl(FavouriteRepo favouriteRepo) {
        this.favouriteRepo = favouriteRepo;
    }

    @Override
    public List<Favourite> getFavouritesByUserId(int userId) throws SQLException {
        return favouriteRepo.getAllFavouritesByUserId(userId);
    }

    @Override
    public void addFavourite(Favourite favourite) throws SQLException {
        favouriteRepo.create(favourite);
    }

    @Override
    public void removeFavourite(int userId, int gameId) throws SQLException {
        favouriteRepo.delete(userId, gameId);
    }
}
