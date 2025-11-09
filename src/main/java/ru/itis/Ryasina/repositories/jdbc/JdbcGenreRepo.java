package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GenreRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcGenreRepo implements GenreRepo {

    private final ConnectionPool pool;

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

    private static final String FIND_BY_NAME_QUERY = """
    SELECT * FROM ggverse_db.genres WHERE name = ?;
""";

    public JdbcGenreRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GENRES_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public Genre findById(int id) throws SQLException {
        Connection connection = pool.getConnection();
        Genre genre = null;
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_ID_QUERY)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                genre = getGenreFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return genre;
    }

    @Override
    public void delete(int id) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(DELETE_GENRE_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void create(Genre genre) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_GENRE_QUERY)) {
            statement.setString(1, genre.getName());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public List<Genre> getAllGenres() throws SQLException {
        Connection connection = pool.getConnection();
        List<Genre> genres = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(GET_ALL_GENRES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                genres.add(getGenreFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return genres;
    }

    @Override
    public Genre findByName(String name) throws SQLException {
        Connection connection = pool.getConnection();
        Genre genre = null;
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_NAME_QUERY)) {
            statement.setString(1, name);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                genre = getGenreFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return genre;
    }

    private Genre getGenreFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        return new Genre(id, name);
    }
}
