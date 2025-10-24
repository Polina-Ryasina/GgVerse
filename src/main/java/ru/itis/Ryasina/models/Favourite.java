package ru.itis.Ryasina.models;

import java.time.LocalDateTime;

public class Favourite {
    private int userId;
    private int gameId;
    private LocalDateTime addedAt;

    public Favourite() {}

    public Favourite(int userId, int gameId, LocalDateTime addedAt) {
        this.userId = userId;
        this.gameId = gameId;
        this.addedAt = addedAt;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getGameId() {
        return gameId;
    }

    public void setGameId(int gameId) {
        this.gameId = gameId;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
