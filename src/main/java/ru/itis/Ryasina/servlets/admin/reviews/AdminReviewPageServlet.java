package ru.itis.Ryasina.servlets.admin.reviews;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.dto.ReviewWithUser;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.io.IOException;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@WebServlet("/admin/reviews")
public class AdminReviewPageServlet extends HttpServlet {

    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            setAttributes(req);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/reviews-page.css"
        );
    }

    private List<ReviewWithUser> getReviews() throws SQLException {
        List<ReviewWithUser> reviews;
        try {
            reviews = reviewService.getAllReviews();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении отзывов", e);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (ReviewWithUser review : reviews) {
            review.setFormattedDate(review.getCreatedAt().format(formatter));
        }

        return reviews;
    }

    private void setAttributes(HttpServletRequest req) throws SQLException {
        req.setAttribute("reviews", getReviews());
        req.setAttribute("body", "/WEB-INF/views/admin/reviews-page.jsp");
        req.setAttribute("pageTitle", "Отзывы — GgVerse");
        req.setAttribute("pageCss", getCssFiles());
    }
}
