package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.models.Genre;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcGameRepo implements GameRepo {

    private final ConnectionPool pool;

    private static final String CREATE_GAMES_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS ggverse_db.games (
                id BIGSERIAL PRIMARY KEY,
                title VARCHAR(256) NOT NULL,
                description TEXT,
                developer VARCHAR(256) NOT NULL,
                release_date DATE,
                cover VARCHAR(256),
                rating DOUBLE PRECISION DEFAULT 0
            );
    """;

    private static final String CREATE_GAME_GENRE_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS ggverse_db.game_genre (
                game_id BIGINT NOT NULL REFERENCES ggverse_db.games(id),
                genre_id BIGINT NOT NULL REFERENCES ggverse_db.genres(id),
                PRIMARY KEY (game_id, genre_id)
            );
    """;

    private static final String INSERT_GAME_QUERY = """
            INSERT INTO ggverse_db.games (title, description, developer, release_date, cover, rating)
            VALUES (?, ?, ?, ?, ?, ?) RETURNING id;
    """;

    private static final String INSERT_GAME_GENRE_QUERY = """
    INSERT INTO ggverse_db.game_genre (game_id, genre_id)
    VALUES (?, ?)
    ON CONFLICT DO NOTHING;
""";

    private static final String SELECT_ALL_GAMES_QUERY = """
            SELECT * FROM ggverse_db.games ORDER BY release_date DESC;
    """;

    private static final String SELECT_GAME_BY_ID_QUERY = """
            SELECT * FROM ggverse_db.games WHERE id = ?;
    """;

    private static final String UPDATE_GAME_QUERY = """
            UPDATE ggverse_db.games
            SET title = ?, description = ?, developer = ?, cover = ?, rating = ?
            WHERE id = ?;
    """;

    private static final String DELETE_GAME_QUERY = """
            DELETE FROM ggverse_db.games WHERE id = ?;
    """;

    private static final String SELECT_GENRES_BY_GAME_QUERY = """
    SELECT g.id, g.name
    FROM ggverse_db.genres g
    JOIN ggverse_db.game_genre gg ON g.id = gg.genre_id
    WHERE gg.game_id = ?;
""";

    private static final String SELECT_PAGED_GAMES_QUERY = """
    SELECT * FROM ggverse_db.games
    ORDER BY release_date DESC
    LIMIT ? OFFSET ?;
""";

    private static final String COUNT_GAMES_QUERY = """
    SELECT COUNT(*) FROM ggverse_db.games;
""";

    public JdbcGameRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GAMES_TABLE_QUERY);
            statement.execute(CREATE_GAME_GENRE_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public Game findById(int id) throws SQLException {
        Connection connection = pool.getConnection();
        Game game = null;
        try (PreparedStatement statement = connection.prepareStatement(SELECT_GAME_BY_ID_QUERY)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                game = getGameFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return game;
    }

    @Override
    public void delete(int id) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(DELETE_GAME_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void create(Game game) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_GAME_QUERY)) {
            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setDate(4, game.getReleaseDate() != null ? Date.valueOf(game.getReleaseDate()) : null);
            statement.setString(5, game.getCover());
            statement.setDouble(6, game.getRating());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                game.setId(resultSet.getInt(1));
            }
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void updateGame(Game game) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_GAME_QUERY)) {
            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setString(4, game.getCover());
            statement.setDouble(5, game.getRating());
            statement.setInt(6, game.getId());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public List<Game> getAllGames() throws SQLException {
        Connection connection = pool.getConnection();
        List<Game> games = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_ALL_GAMES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                games.add(getGameFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public void addGenreToGame(int gameId, int genreId) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(INSERT_GAME_GENRE_QUERY)) {
            ps.setInt(1, gameId);
            ps.setInt(2, genreId);
            ps.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    public List<Genre> getGenresByGameId(int gameId) throws SQLException {
        List<Genre> genres = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement ps = connection.prepareStatement(SELECT_GENRES_BY_GAME_QUERY)) {
            ps.setInt(1, gameId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                genres.add(new Genre(rs.getInt("id"), rs.getString("name")));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return genres;
    }

    @Override
    public List<Game> getGamesByPage(int limit, int offset) throws SQLException {
        List<Game> games = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(SELECT_PAGED_GAMES_QUERY)) {
            statement.setInt(1, limit);
            statement.setInt(2, offset);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                games.add(getGameFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return games;
    }

    @Override
    public int getTotalGamesCount() throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(COUNT_GAMES_QUERY);
             ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return 0;
    }


    private Game getGameFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String title = resultSet.getString("title");
        String description = resultSet.getString("description");
        String developer = resultSet.getString("developer");
        Date sqlDate = resultSet.getDate("release_date");
        LocalDate releaseDate = sqlDate != null ? sqlDate.toLocalDate() : null;
        String cover = resultSet.getString("cover");
        double rating = resultSet.getDouble("rating");
        return new Game(id, title, description, developer, releaseDate, cover, rating);
    }
}
