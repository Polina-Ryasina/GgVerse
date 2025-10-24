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

    public JdbcUserRepo(final ConnectionPool pool) throws SQLException {
        this.pool = pool;
        Connection connection = pool.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_USERS_TABLE_QUERY);
        } finally {
            pool.releaseConnection(connection);
        }
    }

    private static final String CREATE_USERS_TABLE_QUERY = """
            CREATE TABLE IF NOT EXISTS ggverse_db.users (
            id BIGSERIAL PRIMARY KEY,
            nickname VARCHAR(100) NOT NULL,
            login VARCHAR(100) UNIQUE NOT NULL,
            password VARCHAR(25) NOT NULL,
            role VARCHAR(25) NOT NULL,
            avatar TEXT,
            profile_description TEXT,
            registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

    private static final String ADD_USER_QUERY = """
            INSERT INTO ggverse_db.users (nickname, login, password, role, avatar, profile_description)
            VALUES (?, ?, ?, ?, ?, ?);
             """;

    private static final String GET_ALL_USERS_QUERY = """
            SELECT * FROM ggverse_db.users ORDER BY id ASC;
            """;

    private static final String GET_USER_BY_ID_QUERY = """
            SELECT * FROM ggverse_db.users WHERE id = ?;
            """;

    private static final String UPDATE_USER_QUERY = """
            UPDATE ggverse_db.users
            SET nickname=?, login=?, password=?, avatar=?, profile_description=?
            WHERE id = ?;
            """;
    private static final String DELETE_USER_QUERY = """
            DELETE FROM ggverse_db.users WHERE id = ?;
            """;

    @Override
    public void create(User user) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(ADD_USER_QUERY)) {
            statement.setString(1, user.getNickname());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getRole());
            statement.setString(5, user.getAvatar());
            statement.setString(6, user.getProfileDescription());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка добавления нового пользователя", e);
        }
    }


    @Override
    public void updateUser(User user) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_USER_QUERY)) {

            statement.setString(1, user.getNickname());
            statement.setString(2, user.getLogin());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getAvatar());
            statement.setString(5, user.getProfileDescription());
            statement.setInt(6, user.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления данных пользователя", e);
        }

    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try (Connection connection = pool.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(GET_ALL_USERS_QUERY);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                users.add(getUserFromRow(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения всех пользователей", e);
        }
        return users;
    }


    @Override
    public void delete(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_USER_QUERY)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления пользователя", e);
        }
    }

    @Override
    public User findById(int id) {
        try (Connection connection = pool.getConnection();
             PreparedStatement statement = connection.prepareStatement(GET_USER_BY_ID_QUERY)) {

            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return getUserFromRow(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска пользователя по id", e);
        }
        return null;
    }

    private User getUserFromRow(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String nickname = resultSet.getString("nickname");
        String login = resultSet.getString("login");
        String password = resultSet.getString("password");
        String role = resultSet.getString("role");
        String avatar = resultSet.getString("avatar");
        String profileDescription = resultSet.getString("profile_description");
        LocalDateTime registrationDate = resultSet.getTimestamp("registration_date").toLocalDateTime();

        return new User(id, nickname, login, password, role, avatar, profileDescription, registrationDate);
    }

}
