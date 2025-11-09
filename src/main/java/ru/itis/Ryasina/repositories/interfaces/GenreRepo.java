package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Genre;

import java.sql.SQLException;
import java.util.List;

public interface GenreRepo extends Repo<Genre> {
    List<Genre> getAllGenres() throws SQLException;
    Genre findByName(String name) throws SQLException;
}
