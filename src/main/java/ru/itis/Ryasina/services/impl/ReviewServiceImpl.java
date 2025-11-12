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
    private static final int PAGE_SIZE = 5;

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

    @Override
    public List<ReviewWithUser> getAllReviews() throws SQLException {
        return reviewRepo.getAllReviews();
    }

    @Override
    public List<ReviewWithUser> getPagedReviewsWithUserByGameId(int gameId, int page) throws SQLException {
        int offset = (page - 1) * PAGE_SIZE;
        return reviewRepo.getPagedReviewsWithUserByGameId(gameId, PAGE_SIZE, offset);
    }

    @Override
    public int getReviewPagesCount(int gameId) throws SQLException {
        int total = reviewRepo.countReviewsByGameId(gameId);
        return (int) Math.ceil((double) total / PAGE_SIZE);
    }

    @Override
    public void deleteReview(int reviewId) throws SQLException {
        reviewRepo.delete(reviewId);
    }

}
