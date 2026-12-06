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

@WebServlet("/user/profile")
public class ProfileController extends HttpServlet {

    private UserDAO userDAO = new UserDAO();

    private String clean(String s) {
        return s == null ? "" : s.trim();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User account = (User) request.getSession().getAttribute("account");
        User user = userDAO.getById(account.getId());
        if (user == null) {
            user = account;
        }
        request.setAttribute("user", user);
        request.getRequestDispatcher("/WEB-INF/views/user/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        String action = request.getParameter("action");

        if ("info".equals(action)) {
            String fullName = clean(request.getParameter("fullName"));
            if (fullName.isEmpty()) {
                session.setAttribute("error", "Họ tên không được để trống");
            } else {
                User u = new User();
                u.setId(account.getId());
                u.setFullName(fullName);
                u.setEmail(clean(request.getParameter("email")));
                u.setPhone(clean(request.getParameter("phone")));
                u.setAddress(clean(request.getParameter("address")));
                if (userDAO.updateProfile(u)) {
                    User fresh = userDAO.getById(account.getId());
                    if (fresh != null) {
                        session.setAttribute("account", fresh);
                    }
                    session.setAttribute("msg", "Cập nhật thông tin thành công");
                } else {
                    session.setAttribute("error", "Không thể cập nhật thông tin");
                }
            }
        } else if ("password".equals(action)) {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");
            if (currentPassword == null || newPassword == null || confirmPassword == null) {
                session.setAttribute("error", "Vui lòng nhập đầy đủ thông tin");
            } else if (userDAO.login(account.getUsername(), currentPassword) == null) {
                session.setAttribute("error", "Mật khẩu hiện tại không đúng");
            } else if (newPassword.length() < 6) {
                session.setAttribute("error", "Mật khẩu mới phải có ít nhất 6 ký tự");
            } else if (!newPassword.equals(confirmPassword)) {
                session.setAttribute("error", "Xác nhận mật khẩu không khớp");
            } else if (userDAO.changePassword(account.getId(), newPassword)) {
                session.setAttribute("msg", "Đổi mật khẩu thành công");
            } else {
                session.setAttribute("error", "Không thể đổi mật khẩu");
            }
        }
        response.sendRedirect(request.getContextPath() + "/user/profile");
    }
}
