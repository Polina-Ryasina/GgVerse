package ru.itis.Ryasina.services.interfaces;

import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Review;

import java.sql.SQLException;
import java.util.List;

public interface ReviewService {
    void addReview(int userId, int gameId, int rating, String text) throws SQLException;
    List<ReviewWithUser> getReviewsWithUserByUserId(int gameId) throws SQLException;
    void updateReview(int reviewId, int userId, int rating, String text) throws SQLException;
    void deleteReview(int reviewId, int userId) throws SQLException;
    void deleteReview(int reviewId) throws SQLException;
    Review findById(int reviewId) throws SQLException;
    List<ReviewWithUser> getAllReviews() throws SQLException;
    List<ReviewWithUser> getPagedReviewsWithUserByGameId(int gameId, int page) throws SQLException;
    int getReviewPagesCount(int gameId) throws SQLException;

}
