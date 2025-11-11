package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.models.Genre;

import java.sql.SQLException;
import java.util.List;

public interface GenreService {

    List<Genre> getAllGenres() throws SQLException;

    Genre getGenreById(int id) throws SQLException;

    Genre getGenreByName(String name) throws SQLException;

}
