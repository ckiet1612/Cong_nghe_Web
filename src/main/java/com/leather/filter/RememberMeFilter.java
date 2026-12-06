package com.leather.filter;

import com.leather.dao.RememberTokenDAO;
import com.leather.dao.UserDAO;
import com.leather.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(filterName = "RememberMeFilter")
public class RememberMeFilter implements Filter {

    private final RememberTokenDAO tokenDAO = new RememberTokenDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();
        boolean isStatic = path.startsWith("/assets/");
        HttpSession existing = req.getSession(false);
        boolean loggedIn = existing != null && existing.getAttribute("account") != null;

        if (!loggedIn && !isStatic && req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("remember".equals(c.getName())) {
                    int userId = tokenDAO.findUserId(c.getValue());
                    User user = userId > 0 ? userDAO.getById(userId) : null;
                    if (user != null) {
                        req.getSession().setAttribute("account", user);
                    } else {
                        tokenDAO.delete(c.getValue());
                        Cookie dead = new Cookie("remember", "");
                        dead.setMaxAge(0);
                        dead.setHttpOnly(true);
                        dead.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
                        resp.addCookie(dead);
                    }
                    break;
                }
            }
        }
        chain.doFilter(request, response);
    }
}
