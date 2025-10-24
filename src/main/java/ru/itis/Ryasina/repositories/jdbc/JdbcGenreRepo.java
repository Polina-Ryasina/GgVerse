package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GenreRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcGenreRepo implements GenreRepo {

    private final ConnectionPool pool;

    public JdbcGenreRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GENRES_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    private static final String CREATE_GENRES_TABLE_QUERY = """
                CREATE TABLE IF NOT EXISTS ggverse_db.genres (
                    id BIGSERIAL PRIMARY KEY,
                    name VARCHAR(100) UNIQUE NOT NULL
                );
            """;

    private static final String INSERT_GENRE_QUERY = """
                INSERT INTO ggverse_db.genres (name)
                VALUES (?)
                ON CONFLICT (name) DO NOTHING;
            """;

    private static final String DELETE_GENRE_QUERY = """
                DELETE FROM ggverse_db.genres WHERE id = ?;
            """;

    private static final String FIND_BY_ID_QUERY = """
                SELECT * FROM ggverse_db.genres WHERE id = ?;
            """;

    private static final String GET_ALL_GENRES_QUERY = """
                SELECT * FROM ggverse_db.genres ORDER BY name ASC;
            """;

    @Override
    public Genre findById(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_QUERY)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return getGenreFromRow(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска жанра по id", e);
        }
        return null;
    }

    @Override
    public void delete(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_GENRE_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления жанра", e);
        }
    }

    @Override
    public void create(Genre genre) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_GENRE_QUERY)) {
            statement.setString(1, genre.getName());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления жанра", e);
        }

    }

    @Override
    public List<Genre> getAllGenres() {
        List<Genre> genres = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_ALL_GENRES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                genres.add(getGenreFromRow(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения списка жанров", e);
        }
        return genres;
    }


    private Genre getGenreFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        return new Genre(id, name);
    }
}
