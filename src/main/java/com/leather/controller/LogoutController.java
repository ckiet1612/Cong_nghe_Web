package com.leather.controller;

import com.leather.dao.RememberTokenDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "LogoutController", urlPatterns = {"/logout"})
public class LogoutController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("remember".equals(c.getName())) {
                    new RememberTokenDAO().delete(c.getValue());
                }
            }
        }
        Cookie dead = new Cookie("remember", "");
        dead.setMaxAge(0);
        dead.setHttpOnly(true);
        String ctx = request.getContextPath();
        dead.setPath(ctx.isEmpty() ? "/" : ctx);
        response.addCookie(dead);
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute("msg", "Bạn đã đăng xuất");
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
