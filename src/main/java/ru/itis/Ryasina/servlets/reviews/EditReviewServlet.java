package ru.itis.Ryasina.servlets.reviews;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/review/edit")
public class EditReviewServlet extends HttpServlet {

    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int reviewId = Integer.parseInt(req.getParameter("id"));
        Review review;
        try {
            review = reviewService.findById(reviewId);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при получении отзыва", e);
        }

        User currentUser = (User) req.getSession().getAttribute("user");

        if (review == null || currentUser == null || review.getUserId() != currentUser.getId()) {
            req.getSession().setAttribute("errorMessage", "Редактировать можно только свои отзывы");
            resp.sendRedirect(req.getContextPath() + "/main");
            return;
        }

        req.setAttribute("pageTitle", "Редактирование отзыва");
        req.setAttribute("formAction", "review/edit");
        req.setAttribute("rating", review.getRating());
        req.setAttribute("reviewText", review.getReviewText());
        req.setAttribute("buttonText", "Сохранить");
        req.setAttribute("id", reviewId);
        req.getRequestDispatcher("/WEB-INF/views/review-form.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int reviewId = Integer.parseInt(req.getParameter("id"));
        Review review;
        try {
            review = reviewService.findById(reviewId);
        } catch (SQLException e) {
            throw new ServletException("Ошибка при получении отзыва", e);
        }

        User currentUser = (User) req.getSession().getAttribute("user");

        if (review == null || currentUser == null || review.getUserId() != currentUser.getId()) {
            req.getSession().setAttribute("errorMessage", "Редактировать можно только свои отзывы");
            resp.sendRedirect(req.getContextPath() + "/main");
            return;
        }

        String reviewText = req.getParameter("reviewText");
        int rating = Integer.parseInt(req.getParameter("rating"));

        if (reviewText != null && !reviewText.isBlank() && rating >= 1 && rating <= 5) {
            try {
                reviewService.updateReview(reviewId, currentUser.getId(), rating, reviewText);
            } catch (SQLException e) {
                throw new ServletException("Ошибка при обновлении отзыва", e);
            }
            resp.sendRedirect(req.getContextPath() + "/game?id=" + review.getGameId());
        } else {
            req.getSession().setAttribute("errorMessage", "Некорректные данные");
            resp.sendRedirect(req.getContextPath() + "/review/edit?id=" + reviewId);
        }
    }
}
