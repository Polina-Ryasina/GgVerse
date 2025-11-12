package ru.itis.Ryasina.servlets.admin.users;

import com.cloudinary.utils.ObjectUtils;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import ru.itis.Ryasina.models.User;
import ru.itis.Ryasina.services.interfaces.UserService;
import ru.itis.Ryasina.util.CloudinaryUtil;
import ru.itis.Ryasina.util.DefaultAvatarUtil;

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@MultipartConfig
@WebServlet("/admin/users")
public class AdminUsersPageServlet extends HttpServlet {

    private UserService userService;
    private CloudinaryUtil cloudinaryUtil;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
        this.cloudinaryUtil = (CloudinaryUtil) config.getServletContext().getAttribute("cloudinaryUtil");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        setAttributes(req);
        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String nickname = req.getParameter("nickname");
        String login = req.getParameter("email");
        String password = req.getParameter("password");
        String passwordRepeat = req.getParameter("passwordRepeat");
        String role = req.getParameter("role");
        String profileDescription = req.getParameter("profileDescription");

        if (nickname == null || nickname.isBlank() || login == null || login.isBlank() || password == null || password.isBlank() || passwordRepeat == null || passwordRepeat.isBlank() || role == null || role.isBlank()) {
            req.setAttribute("error", "Никнейм, логин, пароль и роль обязательны к заполнению");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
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
            userService.registerUser(nickname, login, password, passwordRepeat, role, avatarUrl, profileDescription);
            req.setAttribute("showModal", false);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при работе с базой данных", e);
        }
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/users-page.css"
        );
    }

    private List<User> getUsers() {
        List<User> users = null;
        try {
            users = userService.getAllUsers();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        for (User user : users) {
            user.setFormattedDate(user.getRegistrationDate().format(formatter));
        }

        return users;
    }

    private void setAttributes(HttpServletRequest req) {
        req.setAttribute("users", getUsers());
        req.setAttribute("body", "/WEB-INF/views/admin/users-page.jsp");
        req.setAttribute("pageTitle", "Пользователи — GgVerse");
        req.setAttribute("pageCss", getCssFiles());
    }

}
