package ru.itis.Ryasina.repositories.interfaces;

import java.util.Optional;

public interface Repo<T> {
    void create(T entity);
    void delete(int id);
    T findById(int id);
}
