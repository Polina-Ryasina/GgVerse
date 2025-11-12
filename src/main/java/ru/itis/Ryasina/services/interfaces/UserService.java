package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.models.User;

import java.sql.SQLException;
import java.util.List;

public interface UserService {

    void registerUser(String nickname, String login, String password, String passwordRepeat, String role, String avatar, String profileDescription) throws SQLException;

    User login(String login, String password) throws SQLException;

    List<User> getAllUsers() throws SQLException;

    User getUserById(int id) throws SQLException;

    void updateUser(User user) throws SQLException;

    void deleteUser(int id) throws SQLException;
}
