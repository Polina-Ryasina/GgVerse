package ru.itis.Ryasina.servlets.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin")
public class MainAdminPage extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        req.setAttribute("body", "/WEB-INF/views/admin/main-admin-page.jsp");
        req.setAttribute("pageTitle", "Админ-панель — GgVerse");
        req.setAttribute("pageCss", getCssFiles());

        req.getRequestDispatcher("/WEB-INF/views/layout.jsp").forward(req, resp);
    }

    private List<String> getCssFiles() {
        return List.of(
                "page-styles/main-admin-page.css"
        );
    }
}
