package com.leather.filter;

import com.leather.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "AuthFilter")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        User account = (User) session.getAttribute("account");
        String path = req.getServletPath();
        boolean ajax = "XMLHttpRequest".equals(req.getHeader("X-Requested-With"));

        if (account == null) {
            if (ajax) {
                resp.setStatus(401);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"ok\":false,\"login\":true,\"message\":\"Vui lòng đăng nhập để tiếp tục.\"}");
                return;
            }
            if ("GET".equals(req.getMethod())) {
                String url = req.getRequestURI();
                if (req.getQueryString() != null) {
                    url += "?" + req.getQueryString();
                }
                session.setAttribute("redirectAfterLogin", url);
            }
            session.setAttribute("error", "Vui lòng đăng nhập để tiếp tục.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (path.startsWith("/admin") && !account.isAdmin()) {
            if (ajax) {
                resp.setStatus(403);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"ok\":false,\"message\":\"Bạn không có quyền truy cập.\"}");
                return;
            }
            session.setAttribute("error", "Bạn không có quyền truy cập trang quản trị.");
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        chain.doFilter(request, response);
    }
}
