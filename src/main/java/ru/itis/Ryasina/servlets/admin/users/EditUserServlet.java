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

import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static ru.itis.Ryasina.services.impl.UserServiceImpl.getPasswordHash;

@MultipartConfig
@WebServlet("/admin/users/edit")
public class EditUserServlet extends HttpServlet {

    private UserService userService;
    private CloudinaryUtil cloudinaryUtil;

    @Override
    public void init(ServletConfig config) throws ServletException {
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
        this.cloudinaryUtil = (CloudinaryUtil) config.getServletContext().getAttribute("cloudinaryUtil");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String idParam = req.getParameter("id");
        if (idParam == null || idParam.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID пользователя не указан");
            return;
        }

        int userId = Integer.parseInt(idParam);

        String nickname = req.getParameter("nickname");
        String login = req.getParameter("email");
        String password = req.getParameter("password");
        String passwordRepeat = req.getParameter("passwordRepeat");
        String role = req.getParameter("role");
        String profileDescription = req.getParameter("profileDescription");

        if (nickname == null || nickname.isBlank() || login == null || login.isBlank() || role == null || role.isBlank()) {
            req.setAttribute("error", "Никнейм, логин и роль обязательны к заполнению");
            req.setAttribute("showModal", true);
            setAttributes(req);
            req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
            return;
        }

        try {
            User user = userService.getUserById(userId);

            user.setNickname(nickname);
            user.setLogin(login);
            user.setRole(role);
            user.setProfileDescription(profileDescription);

            if (password != null && !password.isBlank()) {

                if (!password.equals(passwordRepeat)) {
                    req.setAttribute("error", "Пароли не совпадают");
                    req.setAttribute("showModal", true);
                    setAttributes(req);
                    req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
                }

                String salt = UUID.randomUUID().toString();
                String saltedPassword = password + salt;
                String passwordHash = getPasswordHash(saltedPassword);
                user.setSalt(salt);
                user.setPasswordHash(passwordHash);
            }

            Part part = req.getPart("avatar");
            if (part != null && part.getSize() > 0) {
                try (InputStream is = part.getInputStream()) {
                    byte[] imageBytes = new byte[is.available()];
                    is.read(imageBytes);
                    Map uploadResult = cloudinaryUtil.getInstance().uploader().upload(imageBytes, ObjectUtils.emptyMap());
                    user.setAvatar((String) uploadResult.get("secure_url"));
                }
            }

            userService.updateUser(user);
            resp.sendRedirect(req.getContextPath() + "/admin/users");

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
        List<User> users;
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
