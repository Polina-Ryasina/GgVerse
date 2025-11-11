package ru.itis.Ryasina.services.impl;

import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.repositories.interfaces.ReviewRepo;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepo reviewRepo;

    public ReviewServiceImpl(ReviewRepo reviewRepo) {
        this.reviewRepo = reviewRepo;
    }

    @Override
    public void addReview(int userId, int gameId, int rating, String text) throws SQLException {
        Review review = new Review();
        review.setUserId(userId);
        review.setGameId(gameId);
        review.setRating(rating);
        review.setReviewText(text);
        review.setCreatedAt(LocalDateTime.now());

        reviewRepo.create(review);
    }

    @Override
    public List<Review> getReviewsByGame(int gameId) throws SQLException {
        return reviewRepo.getReviewsByGameId(gameId);
    }

    @Override
    public List<ReviewWithUser> getReviewsWithUserByGameId(int gameId) throws SQLException {
        return reviewRepo.getReviewsWithUserByGameId(gameId);
    }

    @Override
    public List<ReviewWithUser> getReviewsWithUserByUserId(int userId) throws SQLException {
        return reviewRepo.getReviewsWithUserByUserId(userId);
    }

    @Override
    public void updateReview(int reviewId, int userId, int rating, String text) throws SQLException {
        Review review = reviewRepo.findById(reviewId);
        if (review == null) {
            throw new IllegalArgumentException("Отзыв не найден");
        }
        if (review.getUserId() != userId) {
            throw new IllegalArgumentException("Редактировать можно только свой отзыв");
        }
        review.setRating(rating);
        review.setReviewText(text);
        reviewRepo.updateReview(review);
    }

    @Override
    public void deleteReview(int reviewId, int userId) throws SQLException {
        Review review = reviewRepo.findById(reviewId);
        if (review == null) {
            throw new IllegalArgumentException("Отзыв не найден");
        }
        if (review.getUserId() != userId) {
            throw new IllegalArgumentException("Удалить можно только свой отзыв");
        }
        reviewRepo.delete(reviewId);
    }

    @Override
    public Review findById(int reviewId) throws SQLException {
        return reviewRepo.findById(reviewId);
    }

}
