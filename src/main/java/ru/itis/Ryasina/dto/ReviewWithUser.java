package ru.itis.Ryasina.dto;

import java.sql.SQLException;
import java.time.LocalDateTime;

public class ReviewWithUser {
    private int id;
    private int userId;
    private String nickname;
    private String avatar;
    private int gameId;
    private String gameName;
    private int rating;
    private String reviewText;
    private LocalDateTime createdAt;
    private String formattedDate;

    public ReviewWithUser(int id, int userId, String nickname, String avatar, int gameId, String gameName, int rating, String reviewText, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.nickname = nickname;
        this.avatar = avatar;
        this.gameId = gameId;
        this.gameName = gameName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getNickname() { return nickname; }
    public String getAvatar() { return avatar; }
    public int getGameId() { return gameId; }
    public String getGameName() { return gameName; }
    public int getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getFormattedDate() { return formattedDate; }

    public void setFormattedDate(String formattedDate) throws SQLException {
        this.formattedDate = formattedDate;
    }
}
