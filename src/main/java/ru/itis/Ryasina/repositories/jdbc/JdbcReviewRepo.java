package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.repositories.interfaces.ReviewRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class JdbcReviewRepo implements ReviewRepo {

    private final ConnectionPool pool;

    public JdbcReviewRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_REVIEWS_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    private static final String CREATE_REVIEWS_TABLE_QUERY = """
                CREATE TABLE IF NOT EXISTS ggverse_db.reviews (
                    id BIGSERIAL PRIMARY KEY,
                    user_id INT NOT NULL REFERENCES ggverse_db.users(id),
                    game_id INT NOT NULL REFERENCES ggverse_db.games(id),
                    rating INT CHECK (rating >= 1 AND rating <= 5),
                    review_text TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
            """;

    private static final String INSERT_REVIEW_QUERY = """
                INSERT INTO ggverse_db.reviews (user_id, game_id, rating, review_text)
                VALUES (?, ?, ?, ?);
            """;

    private static final String DELETE_REVIEW_QUERY = """
                DELETE FROM ggverse_db.reviews WHERE id = ?;
            """;

    private static final String GET_REVIEW_BY_ID_QUERY = """
                SELECT * FROM ggverse_db.reviews WHERE id = ?;
            """;

    private static final String UPDATE_REVIEW_QUERY = """
                UPDATE ggverse_db.reviews SET rating = ?, review_text = ? WHERE id = ?;
            """;

    private static final String GET_REVIEWS_BY_GAME_ID_QUERY = """
                SELECT * FROM ggverse_db.reviews WHERE game_id = ? ORDER BY created_at DESC;
            """;

    private static final String GET_REVIEWS_BY_USER_ID_QUERY = """
                SELECT * FROM ggverse_db.reviews WHERE user_id = ? ORDER BY created_at DESC;
            """;

    @Override
    public void updateReview(Review review) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_REVIEW_QUERY)) {
            statement.setInt(1, review.getRating());
            statement.setString(2, review.getReviewText());
            statement.setInt(3, review.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления отзыва", e);
        }

    }

    @Override
    public List<Review> getReviewsByGameId(int gameId) {
        List<Review> reviews = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_BY_GAME_ID_QUERY)) {

            statement.setInt(1, gameId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reviews.add(getReviewFromRow(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения отзывов по игре", e);
        }
        return reviews;
    }

    @Override
    public List<Review> getReviewsByUserId(int userId) {
        List<Review> reviews = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_BY_USER_ID_QUERY)) {

            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    reviews.add(getReviewFromRow(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения отзывов пользователя", e);
        }
        return reviews;
    }

    @Override
    public void create(Review review) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_REVIEW_QUERY)) {
            statement.setInt(1, review.getUserId());
            statement.setInt(2, review.getGameId());
            statement.setInt(3, review.getRating());
            statement.setString(4, review.getReviewText());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления отзыва", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_REVIEW_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления отзыва", e);
        }
    }

    @Override
    public Review findById(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_REVIEW_BY_ID_QUERY)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return getReviewFromRow(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска отзыва по id", e);
        }
        return null;
    }

        private Review getReviewFromRow (ResultSet resultSet) throws SQLException {
            int id = resultSet.getInt("id");
            int userId = resultSet.getInt("user_id");
            int gameId = resultSet.getInt("game_id");
            int rating = resultSet.getInt("rating");
            String reviewText = resultSet.getString("review_text");
            LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

            return new Review(id, userId, gameId, rating, reviewText, createdAt);
        }
    }
