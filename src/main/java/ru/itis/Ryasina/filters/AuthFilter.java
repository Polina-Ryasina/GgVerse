package ru.itis.Ryasina.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.Ryasina.models.User;

import java.io.IOException;
import java.util.List;

@WebFilter(urlPatterns = "/*")
public class AuthFilter extends HttpFilter {

    private final List<String> protectedPaths = List.of("/profile", "/main");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        String path = req.getServletPath();

        if (protectedPaths.contains(path)) {
            HttpSession session = req.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;

            if (user == null) {
                res.sendRedirect(req.getContextPath() + "/registration");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
