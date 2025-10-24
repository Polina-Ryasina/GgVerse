package ru.itis.Ryasina.models;
import java.time.LocalDateTime;

public class User {
    private int id;
    private String nickname;
    private String login;
    private String password;
    private String role;
    private String avatar;
    private String profileDescription;
    private LocalDateTime registrationDate;

    public User() {}


    public User(int id, String name, String login, String password, String role, String avatar, String profileDescription, LocalDateTime registrationDate) {
        this.id = id;
        this.nickname = name;
        this.login = login;
        this.password = password;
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

    public String getPassword() {
        return password;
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

    public void setId(int id) {
        this.id = id;
    }

    public void setNickname(String name) {
        this.nickname = name;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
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
}
