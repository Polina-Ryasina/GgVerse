package ru.itis.Ryasina.repositories.interfaces;

import java.sql.SQLException;
import java.util.Optional;

public interface Repo<T> {
    void create(T entity) throws SQLException;
    void delete(int id) throws SQLException;
    T findById(int id) throws SQLException;
}
