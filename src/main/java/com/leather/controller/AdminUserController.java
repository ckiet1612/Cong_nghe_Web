package com.leather.controller;

import com.leather.dao.UserDAO;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AdminUserController", urlPatterns = {"/admin/users"})
public class AdminUserController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    private int parseInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        String role = request.getParameter("role");
        if (q == null) {
            q = "";
        }
        if (role == null) {
            role = "";
        }
        request.setAttribute("users", userDAO.search(q, role));
        request.setAttribute("q", q);
        request.setAttribute("role", role);
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        String action = request.getParameter("action");
        int id = parseInt(request.getParameter("id"), 0);

        if (account != null && account.getId() == id) {
            session.setAttribute("error", "Không thể thay đổi tài khoản đang đăng nhập");
        } else if ("role".equals(action)) {
            String role = request.getParameter("role");
            if ("user".equals(role) || "admin".equals(role)) {
                if (userDAO.updateRole(id, role)) {
                    session.setAttribute("msg", "Đã cập nhật vai trò người dùng.");
                } else {
                    session.setAttribute("error", "Cập nhật vai trò thất bại.");
                }
            } else {
                session.setAttribute("error", "Vai trò không hợp lệ.");
            }
        } else if ("delete".equals(action)) {
            if (userDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa người dùng.");
            } else {
                session.setAttribute("error", "Không thể xóa người dùng này (có thể đã có đơn hàng).");
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}
