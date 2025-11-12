package ru.itis.Ryasina.models;
import java.time.LocalDateTime;

public class User {
    private int id;
    private String nickname;
    private String login;
    private String passwordHash;
    private String salt;
    private String role;
    private String avatar;
    private String profileDescription;
    private LocalDateTime registrationDate;
    private String formattedDate;

    public User() {}

    public User(int id, String nickname, String login, String passwordHash, String salt, String role, String avatar, String profileDescription, LocalDateTime registrationDate) {
        this.id = id;
        this.nickname = nickname;
        this.login = login;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.avatar = avatar;
        this.profileDescription = profileDescription;
        this.registrationDate = registrationDate;
    }

    public User(String nickname, String login, String passwordHash, String salt, String role, String avatar, String profileDescription, LocalDateTime registrationDate) {
        this.nickname = nickname;
        this.login = login;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
        this.avatar = avatar;
        this.profileDescription = profileDescription;
        this.registrationDate = registrationDate;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }

    public String getProfileDescription() {
        return profileDescription;
    }

    public String getAvatar() {
        return avatar;
    }

    public String getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getLogin() {
        return login;
    }

    public String getNickname() {
        return nickname;
    }

    public int getId() {
        return id;
    }

    public String getFormattedDate() {
        return formattedDate;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNickname(String name) {
        this.nickname = name;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public void setProfileDescription(String profileDescription) {
        this.profileDescription = profileDescription;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public void setFormattedDate(String formattedDate) {
        this.formattedDate = formattedDate;
    }
}
