package ru.itis.Ryasina.servlets;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.Ryasina.services.interfaces.UserService;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(name = "SignUpServlet", urlPatterns = "/registration")
public class SignUpServlet extends HttpServlet {
    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("action", "registration");
        req.getRequestDispatcher("/WEB-INF/views/auth/auth-page.jsp").forward(req, resp);
    }


    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String nickname = req.getParameter("nickname");
        String login = req.getParameter("email");
        String password = req.getParameter("password");
        String passwordRepeat = req.getParameter("passwordRepeat");
        String avatar = req.getParameter("avatar");
        String profileDescription = req.getParameter("profileDescription");

        if (nickname == null || nickname.isBlank() || login == null || login.isBlank() || password == null || password.isBlank() || passwordRepeat == null || passwordRepeat.isBlank()) {
            req.setAttribute("error", "Никнейм, логин и пароль обязательны к заполнению");
            req.getRequestDispatcher("/WEB-INF/views/auth/registration-form.jsp").forward(req, resp);
            return;
        }

        try {
            userService.registerUser(nickname, login, password, passwordRepeat, avatar, profileDescription);
            resp.sendRedirect(req.getContextPath() + "/login");

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("action", "registration");
            req.getRequestDispatcher("/WEB-INF/views/auth/auth-page.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при работе с базой данных", e);
        }
    }
}
