package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Genre;

import java.util.List;

public interface GenreRepo extends Repo<Genre> {
    List<Genre> getAllGenres();
}
