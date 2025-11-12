package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.repositories.interfaces.ReviewRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcReviewRepo implements ReviewRepo {

    private final ConnectionPool pool;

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

    private static final String GET_REVIEWS_WITH_USER_BY_GAME_ID_QUERY = """
                SELECT r.id, r.user_id, u.nickname, u.avatar, r.game_id, g.title, r.rating, r.review_text, r.created_at
                FROM ggverse_db.reviews r
                JOIN ggverse_db.users u ON r.user_id = u.id
                JOIN ggverse_db.games g ON r.game_id = g.id
                WHERE r.game_id = ?
                ORDER BY r.created_at DESC;
            """;

    private static final String GET_REVIEWS_WITH_USER_BY_USER_ID_QUERY = """
                SELECT r.id, r.user_id, u.nickname, u.avatar, r.game_id, g.title, r.rating, r.review_text, r.created_at
                FROM ggverse_db.reviews r
                JOIN ggverse_db.users u ON r.user_id = u.id
                JOIN ggverse_db.games g ON r.game_id = g.id
                WHERE r.user_id = ?
                ORDER BY r.created_at DESC;
            """;

    private static final String GET_ALL_REVIEWS_QUERY = """
            SELECT r.id, r.user_id, u.nickname, u.avatar, r.game_id, g.title, r.rating, r.review_text, r.created_at
            FROM ggverse_db.reviews r
            JOIN ggverse_db.users u ON r.user_id = u.id
            JOIN ggverse_db.games g ON r.game_id = g.id
            ORDER BY r.created_at DESC;
            """;

    private static final String GET_PAGED_REVIEWS_BY_GAME_ID_QUERY = """
                SELECT r.id, r.user_id, u.nickname, u.avatar, r.game_id, g.title, r.rating, r.review_text, r.created_at
                FROM ggverse_db.reviews r
                JOIN ggverse_db.users u ON r.user_id = u.id
                JOIN ggverse_db.games g ON r.game_id = g.id
                WHERE r.game_id = ?
                ORDER BY r.created_at DESC
                LIMIT ? OFFSET ?;
            """;

    private static final String COUNT_REVIEWS_BY_GAME_ID_QUERY = """
                SELECT COUNT(*) FROM ggverse_db.reviews WHERE game_id = ?;
            """;

    public JdbcReviewRepo(ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_REVIEWS_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void create(Review review) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(INSERT_REVIEW_QUERY)) {
            statement.setInt(1, review.getUserId());
            statement.setInt(2, review.getGameId());
            statement.setInt(3, review.getRating());
            statement.setString(4, review.getReviewText());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void updateReview(Review review) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_REVIEW_QUERY)) {
            statement.setInt(1, review.getRating());
            statement.setString(2, review.getReviewText());
            statement.setInt(3, review.getId());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(DELETE_REVIEW_QUERY)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public Review findById(int id) throws SQLException {
        Connection connection = pool.getConnection();
        Review review = null;
        try (PreparedStatement statement = connection.prepareStatement(GET_REVIEW_BY_ID_QUERY)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                review = getReviewFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return review;
    }

    @Override
    public List<Review> getReviewsByGameId(int gameId) throws SQLException {
        Connection connection = pool.getConnection();
        List<Review> reviews = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_BY_GAME_ID_QUERY)) {
            statement.setInt(1, gameId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                reviews.add(getReviewFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return reviews;
    }

    @Override
    public List<ReviewWithUser> getReviewsWithUserByGameId(int gameId) throws SQLException {
        List<ReviewWithUser> reviews = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_WITH_USER_BY_GAME_ID_QUERY)) {
            statement.setInt(1, gameId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int userId = resultSet.getInt("user_id");
                String nickname = resultSet.getString("nickname");
                String avatar = resultSet.getString("avatar");
                int gameIdRow = resultSet.getInt("game_id");
                String gameName = resultSet.getString("title");
                int rating = resultSet.getInt("rating");
                String reviewText = resultSet.getString("review_text");
                LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                reviews.add(new ReviewWithUser(id, userId, nickname, avatar, gameIdRow, gameName, rating, reviewText, createdAt));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return reviews;
    }

    @Override
    public List<ReviewWithUser> getReviewsWithUserByUserId(int userId) throws SQLException {
        List<ReviewWithUser> reviews = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(GET_REVIEWS_WITH_USER_BY_USER_ID_QUERY)) {
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int userIdRow = resultSet.getInt("user_id");
                String nickname = resultSet.getString("nickname");
                String avatar = resultSet.getString("avatar");
                int gameId = resultSet.getInt("game_id");
                String gameName = resultSet.getString("title");
                int rating = resultSet.getInt("rating");
                String reviewText = resultSet.getString("review_text");
                LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                reviews.add(new ReviewWithUser(id, userIdRow, nickname, avatar, gameId, gameName, rating, reviewText, createdAt));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return reviews;
    }

    @Override
    public List<ReviewWithUser> getPagedReviewsWithUserByGameId(int gameId, int limit, int offset) throws SQLException {
        List<ReviewWithUser> reviews = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(GET_PAGED_REVIEWS_BY_GAME_ID_QUERY)) {
            statement.setInt(1, gameId);
            statement.setInt(2, limit);
            statement.setInt(3, offset);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int userId = resultSet.getInt("user_id");
                String nickname = resultSet.getString("nickname");
                String avatar = resultSet.getString("avatar");
                int gameIdRow = resultSet.getInt("game_id");
                String gameName = resultSet.getString("title");
                int rating = resultSet.getInt("rating");
                String reviewText = resultSet.getString("review_text");
                LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();
                reviews.add(new ReviewWithUser(id, userId, nickname, avatar, gameIdRow, gameName, rating, reviewText, createdAt));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return reviews;
    }

    @Override
    public int countReviewsByGameId(int gameId) throws SQLException {
        Connection connection = pool.getConnection();
        int count = 0;
        try (PreparedStatement statement = connection.prepareStatement(COUNT_REVIEWS_BY_GAME_ID_QUERY)) {
            statement.setInt(1, gameId);
            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return count;
    }

    @Override
    public List<ReviewWithUser> getAllReviews() throws SQLException {
        List<ReviewWithUser> reviews = new ArrayList<>();
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(GET_ALL_REVIEWS_QUERY)) {
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                int userId = resultSet.getInt("user_id");
                String nickname = resultSet.getString("nickname");
                String avatar = resultSet.getString("avatar");
                int gameId = resultSet.getInt("game_id");
                String gameName = resultSet.getString("title");
                int rating = resultSet.getInt("rating");
                String reviewText = resultSet.getString("review_text");
                LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

                reviews.add(new ReviewWithUser(id, userId, nickname, avatar, gameId, gameName, rating, reviewText, createdAt));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return reviews;
    }

    private Review getReviewFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        int userId = resultSet.getInt("user_id");
        int gameId = resultSet.getInt("game_id");
        int rating = resultSet.getInt("rating");
        String reviewText = resultSet.getString("review_text");
        LocalDateTime createdAt = resultSet.getTimestamp("created_at").toLocalDateTime();

        return new Review(id, userId, gameId, rating, reviewText, createdAt);
    }
}
