package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GenreRepo;
import ru.itis.Ryasina.services.interfaces.GenreService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GenreServiceImpl implements GenreService {

    private final GenreRepo genreRepo;

    public GenreServiceImpl(GenreRepo genreRepo) {
        this.genreRepo = genreRepo;
    }

    @Override
    public List<Genre> getAllGenres() throws SQLException {
        return genreRepo.getAllGenres();
    }

    @Override
    public Genre getGenreById(int id) throws SQLException {
        return genreRepo.findById(id);
    }

    @Override
    public Genre getGenreByName(String name) throws SQLException {
        return genreRepo.findByName(name);
    }
}
