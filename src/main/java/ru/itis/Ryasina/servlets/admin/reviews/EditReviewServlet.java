package ru.itis.Ryasina.servlets.admin.reviews;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.models.Review;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/reviews/edit")
public class EditReviewServlet extends HttpServlet {

    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        String ratingParam = req.getParameter("rating");
        String reviewText = req.getParameter("reviewText");

        if (idParam == null || idParam.isBlank() || ratingParam == null || ratingParam.isBlank() || reviewText == null || reviewText.isBlank()) {
            req.setAttribute("error", "Все поля обязательны к заполнению");
            req.setAttribute("showReviewModal", true);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            return;
        }

        try {
            int reviewId = Integer.parseInt(idParam);
            int rating = Integer.parseInt(ratingParam);

            Review review = reviewService.findById(reviewId);
            if (review == null) {
                req.setAttribute("error", "Отзыв не найден");
                req.setAttribute("showReviewModal", true);
                req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
                return;
            }

            review.setRating(rating);
            review.setReviewText(reviewText);

            reviewService.updateReview(review.getId(), review.getUserId(), review.getRating(), review.getReviewText());

            resp.sendRedirect(req.getContextPath() + "/admin/reviews");

        } catch (NumberFormatException e) {
            req.setAttribute("error", "Некорректный формат числа");
            req.setAttribute("showReviewModal", true);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при работе с базой данных", e);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("showReviewModal", true);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        }
    }
}
