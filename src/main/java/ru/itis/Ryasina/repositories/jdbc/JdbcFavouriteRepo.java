package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Favourite;
import ru.itis.Ryasina.repositories.interfaces.FavouriteRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class JdbcFavouriteRepo implements FavouriteRepo {

    private final ConnectionPool pool;

    public JdbcFavouriteRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_FAVOURITES_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    private static final String CREATE_FAVOURITES_TABLE_QUERY = """
                CREATE TABLE IF NOT EXISTS ggverse_db.favourites (
                    user_id INT NOT NULL REFERENCES ggverse_db.users(id),
                    game_id INT NOT NULL REFERENCES ggverse_db.games(id),
                    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    PRIMARY KEY (user_id, game_id)
                );
            """;

    private static final String INSERT_FAVOURITE_QUERY = """
                INSERT INTO ggverse_db.favourites (user_id, game_id)
                VALUES (?, ?)
                ON CONFLICT (user_id, game_id) DO NOTHING;
            """;

    private static final String DELETE_FAVOURITE_QUERY = """
                DELETE FROM ggverse_db.favourites WHERE user_id = ? AND game_id = ?;
            """;

    private static final String FIND_BY_USER_AND_GAME_QUERY = """
                SELECT * FROM ggverse_db.favourites WHERE user_id = ? AND game_id = ?;
            """;

    private static final String FIND_BY_ID_QUERY = """
                SELECT * FROM ggverse_db.favourites WHERE user_id = ?;
            """;

    private static final String GET_ALL_BY_USER_ID_QUERY = """
                SELECT * FROM ggverse_db.favourites WHERE user_id = ? ORDER BY added_at DESC;
            """;

    @Override
    public List<Favourite> getAllFavouritesByUserId(int userId) {
        List<Favourite> favourites = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_ALL_BY_USER_ID_QUERY)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    favourites.add(getFavouriteFromRow(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения избранных игр пользователя", e);
        }
        return favourites;
    }

    @Override
    public Favourite findByUserIdAndGameId(int userId, int gameId) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(FIND_BY_USER_AND_GAME_QUERY)) {
            statement.setInt(1, userId);
            statement.setInt(2, gameId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return getFavouriteFromRow(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска избранного по userId и gameId", e);
        }
        return null;
    }

    @Override
    public void create(Favourite favourite) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_FAVOURITE_QUERY)) {
            statement.setInt(1, favourite.getUserId());
            statement.setInt(2, favourite.getGameId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления игры в избранное", e);
        }
    }

    @Override
    public void delete(int userId, int gameId) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_FAVOURITE_QUERY)) {
            statement.setInt(1, userId);
            statement.setInt(2, gameId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления из избранного", e);
        }
    }

    private Favourite getFavouriteFromRow(ResultSet resultSet) throws SQLException {
        int userId = resultSet.getInt("user_id");
        int gameId = resultSet.getInt("game_id");
        LocalDateTime addedAt = resultSet.getTimestamp("added_at").toLocalDateTime();
        return new Favourite(userId, gameId, addedAt);
    }

}
