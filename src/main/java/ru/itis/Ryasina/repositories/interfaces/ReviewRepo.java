package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.models.Review;

import java.util.List;

public interface ReviewRepo extends Repo<Review> {
    void updateReview(Review review);
    List<Review> getReviewsByGameId(int gameId);
    List<Review> getReviewsByUserId(int userId);
}
