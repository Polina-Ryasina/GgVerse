package ru.itis.Ryasina.repositories.jdbc;

import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.repositories.interfaces.UserRepo;
import ru.itis.Ryasina.util.ConnectionPool;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JdbcUserRepo implements UserRepo {

    private final ConnectionPool pool;

    private static final String CREATE_USERS_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS ggverse_db.users (
                id BIGSERIAL PRIMARY KEY,
                nickname VARCHAR(100) UNIQUE NOT NULL,
                login VARCHAR(100) UNIQUE NOT NULL,
                password_hash VARCHAR(512) NOT NULL,
                salt VARCHAR(50) NOT NULL,
                role VARCHAR(25) NOT NULL,
                avatar TEXT,
                profile_description TEXT,
                registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
    """;

    private static final String ADD_USER_QUERY = """
            INSERT INTO ggverse_db.users (nickname, login, password_hash, salt, role, avatar, profile_description)
            VALUES (?, ?, ?, ?, ?, ?, ?);
    """;

    private static final String GET_ALL_USERS_QUERY = """
            SELECT * FROM ggverse_db.users ORDER BY id ASC;
    """;

    private static final String GET_USER_BY_ID_QUERY = """
            SELECT * FROM ggverse_db.users WHERE id = ?;
    """;

    private static final String GET_USER_BY_LOGIN_QUERY = """
            SELECT * FROM ggverse_db.users WHERE login = ?;
    """;

    private static final String GET_USER_BY_NICKNAME_QUERY = """
            SELECT * FROM ggverse_db.users WHERE nickname = ?;
    """;

    private static final String UPDATE_USER_QUERY = """
            UPDATE ggverse_db.users
            SET nickname=?, login=?, password_hash=?, salt=?, role=?, avatar=?, profile_description=?
            WHERE id = ?;
    """;

    private static final String DELETE_USER_QUERY = """
            DELETE FROM ggverse_db.users WHERE id = ?;
    """;

    public JdbcUserRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_USERS_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void create(User user) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(ADD_USER_QUERY)) {
            statement.setString(1, user.getNickname());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getSalt());
            statement.setString(5, user.getRole());
            statement.setString(6, user.getAvatar());
            statement.setString(7, user.getProfileDescription());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public void updateUser(User user) throws SQLException {
        Connection connection = pool.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_USER_QUERY)) {
            statement.setString(1, user.getNickname());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getSalt());
            statement.setString(5, user.getRole());
            statement.setString(6, user.getAvatar());
            statement.setString(7, user.getProfileDescription());
            statement.setInt(8, user.getId());
            statement.executeUpdate();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public List<User> getAllUsers() throws SQLException {
        Connection connection = pool.getConnection();
        List<User> users = new ArrayList<>();
        try (PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_USERS_QUERY);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                users.add(getUserFromRow(resultSet));
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return users;
    }

    @Override
    public void delete(int id) throws SQLException {
        Connection connection = pool.getConnection();
        try {
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM ggverse_db.reviews WHERE user_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = connection.prepareStatement("DELETE FROM ggverse_db.favourites WHERE user_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            try (PreparedStatement stmt = connection.prepareStatement(DELETE_USER_QUERY)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            connection.commit();
        } finally {
            pool.releaseConnection(connection);
        }
    }

    @Override
    public User findById(int id) throws SQLException {
        Connection connection = pool.getConnection();
        User user = null;
        try (PreparedStatement statement = connection.prepareStatement(GET_USER_BY_ID_QUERY)) {
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                user = getUserFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return user;
    }

    @Override
    public User findByLogin(String login) throws SQLException {
        Connection connection = pool.getConnection();
        User user = null;
        try (PreparedStatement statement = connection.prepareStatement(GET_USER_BY_LOGIN_QUERY)) {
            statement.setString(1, login);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                user = getUserFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return user;
    }

    @Override
    public User findByNickname(String nickname) throws SQLException {
        Connection connection = pool.getConnection();
        User user = null;
        try (PreparedStatement statement = connection.prepareStatement(GET_USER_BY_NICKNAME_QUERY)) {
            statement.setString(1, nickname);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                user = getUserFromRow(resultSet);
            }
        } finally {
            pool.releaseConnection(connection);
        }
        return user;
    }

    private User getUserFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String nickname = resultSet.getString("nickname");
        String login = resultSet.getString("login");
        String passwordHash = resultSet.getString("password_hash");
        String salt = resultSet.getString("salt");
        String role = resultSet.getString("role");
        String avatar = resultSet.getString("avatar");
        String profileDescription = resultSet.getString("profile_description");
        LocalDateTime registrationDate = resultSet.getTimestamp("registration_date").toLocalDateTime();

        return new User(id, nickname, login, passwordHash, salt, role, avatar, profileDescription, registrationDate);
    }
}
