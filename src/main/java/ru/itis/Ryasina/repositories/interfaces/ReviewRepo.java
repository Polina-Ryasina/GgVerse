package ru.itis.Ryasina.repositories.interfaces;

import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Review;

import java.sql.SQLException;
import java.util.List;

public interface ReviewRepo extends Repo<Review> {
    void updateReview(Review review) throws SQLException;
    List<Review> getReviewsByGameId(int gameId) throws SQLException;
    List<ReviewWithUser> getReviewsWithUserByGameId(int gameId) throws SQLException;
    List<ReviewWithUser> getReviewsWithUserByUserId(int userId) throws SQLException;
    List<ReviewWithUser> getAllReviews() throws SQLException;
    List<ReviewWithUser> getPagedReviewsWithUserByGameId(int gameId, int limit, int offset) throws SQLException;
    int countReviewsByGameId(int gameId) throws SQLException;
}
