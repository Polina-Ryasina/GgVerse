package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Game;
import ru.itis.Ryasina.repositories.interfaces.GameRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class JdbcGameRepo implements GameRepo {

    private final ConnectionPool pool;

    public JdbcGameRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        try (Connection connection = pool.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_GAMES_TABLE_QUERY);
            statement.execute(CREATE_GAME_GENRE_TABLE_QUERY);
        }
    }

    private static final String CREATE_GAMES_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS ggverse_db.games (
                id BIGSERIAL PRIMARY KEY,
                title VARCHAR(100) NOT NULL,
                description TEXT,
                developer VARCHAR(100) NOT NULL,
                release_date DATE,
                cover VARCHAR(255),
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
            VALUES (?, ?, ?, ?, ?, ?);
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


    @Override
    public Game findById(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_GAME_BY_ID_QUERY)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return getGameFromRow(resultSet);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска игры по id", e);
        }
        return null;
    }

    @Override
    public void delete(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_GAME_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления игры", e);
        }

    }

    @Override
    public void create(Game game) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_GAME_QUERY)) {

            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setDate(4, game.getReleaseDate() != null ? Date.valueOf(game.getReleaseDate()) : null);
            statement.setString(5, game.getCover());
            statement.setDouble(6, game.getRating());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления новой игры", e);
        }
    }

    @Override
    public void updateGame(Game game) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_GAME_QUERY)) {

            statement.setString(1, game.getTitle());
            statement.setString(2, game.getDescription());
            statement.setString(3, game.getDeveloper());
            statement.setString(4, game.getCover());
            statement.setDouble(5, game.getRating());
            statement.setInt(6, game.getId());
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления данных игры", e);
        }
    }

    @Override
    public List<Game> getAllGames() {
        List<Game> games = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_GAMES_QUERY);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                games.add(getGameFromRow(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения списка всех игр", e);
        }
        return games;
    }

    private Game getGameFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String title = resultSet.getString("title");
        String description = resultSet.getString("description");
        String developer = resultSet.getString("developer");
        Date sqlDate = resultSet.getDate("release_date");
        LocalDate releaseDate = (sqlDate != null) ? sqlDate.toLocalDate() : null;
        String cover = resultSet.getString("cover");
        double rating = resultSet.getDouble("rating");

        return new Game(id, title, description, developer, releaseDate, cover, rating);
    }
}
