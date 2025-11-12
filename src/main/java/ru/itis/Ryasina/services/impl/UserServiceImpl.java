package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.repositories.interfaces.UserRepo;
import ru.itis.Ryasina.services.interfaces.UserService;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private static final Base64.Encoder base64Encoder = Base64.getEncoder();

    public UserServiceImpl(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public void registerUser(String nickname, String login, String password, String passwordRepeat, String role, String avatar, String profileDescription) throws SQLException {
        if (!password.equals(passwordRepeat)) {
            throw new IllegalArgumentException("Пароли не совпадают");
        }

        if (userRepo.findByLogin(login) != null) {
            throw new IllegalArgumentException("Пользователь с таким логином уже существует");
        }

        if (userRepo.findByNickname(nickname) != null) {
            throw new IllegalArgumentException("Никнейм уже занят!");
        }

        String salt = UUID.randomUUID().toString();
        String saltedPassword = password + salt;
        String passwordHash = getPasswordHash(saltedPassword);

        User user = new User(
                nickname,
                login,
                passwordHash,
                salt,
                role,
                (avatar != null && !avatar.isBlank()) ? avatar : null,
                (profileDescription != null && !profileDescription.isBlank()) ? profileDescription : null,
                LocalDateTime.now()
        );

        userRepo.create(user);
    }

    @Override
    public User login(String login, String password) throws SQLException {
        User user = userRepo.findByLogin(login);
        if (user == null) {
            throw new IllegalArgumentException("Пользователь не найден");
        }

        String saltedPassword = password + user.getSalt();
        String passwordHash = getPasswordHash(saltedPassword);

        if (!passwordHash.equals(user.getPasswordHash())) {
            throw new IllegalArgumentException("Неверный пароль");
        }

        return user;
    }

    @Override
    public List<User> getAllUsers() throws SQLException {
        return userRepo.getAllUsers();
    }

    @Override
    public User getUserById(int id) throws SQLException {
        return userRepo.findById(id);
    }

    @Override
    public void updateUser(User user) throws SQLException {
        userRepo.updateUser(user);
    }

    @Override
    public void deleteUser(int id) throws SQLException {
        userRepo.delete(id);
    }

    public static String getPasswordHash(String saltedPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            return base64Encoder.encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка при хэшировании пароля", e);
        }
    }
}
