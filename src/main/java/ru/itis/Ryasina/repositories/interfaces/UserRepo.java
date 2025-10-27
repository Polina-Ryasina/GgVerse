package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.User;

import java.sql.SQLException;
import java.util.List;

public interface UserRepo extends Repo<User> {
    void updateUser(User user) throws SQLException;
    List<User> getAllUsers() throws SQLException;
    User findByLogin(String login) throws SQLException;
    User findByNickname(String nickname) throws SQLException;
}
