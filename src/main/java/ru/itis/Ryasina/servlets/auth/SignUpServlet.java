package ru.itis.Ryasina.servlets.auth;

import com.cloudinary.utils.ObjectUtils;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import ru.itis.Ryasina.services.interfaces.UserService;
import ru.itis.Ryasina.util.CloudinaryUtil;
import ru.itis.Ryasina.util.DefaultAvatarUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.util.Map;

@MultipartConfig
@WebServlet(name = "SignUpServlet", urlPatterns = "/registration")
public class SignUpServlet extends HttpServlet {

    private UserService userService;
    private CloudinaryUtil cloudinaryUtil;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
        this.cloudinaryUtil = (CloudinaryUtil) config.getServletContext().getAttribute("cloudinaryUtil");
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
        String profileDescription = req.getParameter("profileDescription");

        if (nickname == null || nickname.isBlank() || login == null || login.isBlank() || password == null || password.isBlank() || passwordRepeat == null || passwordRepeat.isBlank()) {
            req.setAttribute("error", "Никнейм, логин и пароль обязательны к заполнению");
            req.getRequestDispatcher("/WEB-INF/views/auth/registration-form.jsp").forward(req, resp);
            return;
        }

        String avatarUrl = null;
        Part part = req.getPart("avatar");
        System.out.println(part == null);
        if (part != null && part.getSize() > 0) {
            try (InputStream is = part.getInputStream()) {
                byte[] imageBytes = new byte[is.available()];
                int bytesRead = is.read(imageBytes);
                Map uploadResult = cloudinaryUtil.getInstance().uploader().upload(imageBytes, ObjectUtils.emptyMap());
                avatarUrl = (String) uploadResult.get("secure_url");
            }
        } else {
            avatarUrl = DefaultAvatarUtil.chooseDefaultAvatar();
        }

        try {
            userService.registerUser(nickname, login, password, passwordRepeat, avatarUrl, profileDescription);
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
