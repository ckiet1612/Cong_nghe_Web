package com.leather.controller;

import com.leather.dao.UserDAO;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    private String get(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        if (v == null) {
            return "";
        }
        return v.trim();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("account") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/public/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = get(request, "username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");
        String fullName = get(request, "fullName");
        String email = get(request, "email");
        String phone = get(request, "phone");
        String address = get(request, "address");
        if (password == null) {
            password = "";
        }
        if (confirm == null) {
            confirm = "";
        }

        String error = null;
        if (!username.matches("[A-Za-z0-9_]{4,50}")) {
            error = "Tên đăng nhập phải từ 4 đến 50 ký tự, chỉ gồm chữ cái, chữ số và dấu gạch dưới.";
        } else if (password.length() < 6) {
            error = "Mật khẩu phải có ít nhất 6 ký tự.";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu xác nhận không khớp.";
        } else if (fullName.isEmpty()) {
            error = "Vui lòng nhập họ và tên.";
        } else if (userDAO.existsUsername(username)) {
            error = "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.";
        }

        if (error == null) {
            User u = new User();
            u.setUsername(username);
            u.setPassword(password);
            u.setFullName(fullName);
            u.setEmail(email);
            u.setPhone(phone);
            u.setAddress(address);
            if (!userDAO.register(u)) {
                error = "Đăng ký thất bại, vui lòng thử lại.";
            }
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("username", username);
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("phone", phone);
            request.setAttribute("address", address);
            request.getRequestDispatcher("/WEB-INF/views/public/register.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("msg", "Đăng ký thành công, vui lòng đăng nhập.");
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
