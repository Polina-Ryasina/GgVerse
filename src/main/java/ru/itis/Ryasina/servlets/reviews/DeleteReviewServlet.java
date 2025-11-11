package ru.itis.Ryasina.servlets.reviews;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.ReviewService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/review/delete")
public class DeleteReviewServlet extends HttpServlet {

    private ReviewService reviewService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        reviewService = (ReviewService) config.getServletContext().getAttribute("reviewService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = (User) req.getSession().getAttribute("user");
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        int reviewId = Integer.parseInt(req.getParameter("id"));

        try {
            reviewService.deleteReview(reviewId, currentUser.getId());
        } catch (IllegalArgumentException | SQLException e) {
            req.getSession().setAttribute("errorMessage", e.getMessage());
        }

        resp.sendRedirect(req.getHeader("referer"));
    }
}

