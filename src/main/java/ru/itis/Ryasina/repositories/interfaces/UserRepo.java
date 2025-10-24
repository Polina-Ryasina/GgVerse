package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.User;

import java.util.List;

public interface UserRepo extends Repo<User> {
    void updateUser(User user);
    List<User> getAllUsers();
}
