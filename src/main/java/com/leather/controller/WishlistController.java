package com.leather.controller;

import com.leather.dao.ProductDAO;
import com.leather.dao.WishlistDAO;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "WishlistController", urlPatterns = {"/user/wishlist"})
public class WishlistController extends HttpServlet {

    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private int parseInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private void writeJson(HttpServletResponse response, String json) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(json);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User account = (User) request.getSession().getAttribute("account");
        request.setAttribute("products", wishlistDAO.getByUser(account.getId()));
        request.getRequestDispatcher("/WEB-INF/views/user/wishlist.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        String action = request.getParameter("action");
        int productId = parseInt(request.getParameter("productId"), 0);
        boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
        String ctx = request.getContextPath();

        if ("remove".equals(action)) {
            wishlistDAO.remove(account.getId(), productId);
            session.setAttribute("msg", "Đã bỏ khỏi yêu thích");
            response.sendRedirect(ctx + "/user/wishlist");
            return;
        }

        if (!"toggle".equals(action) || productDAO.getById(productId) == null) {
            if (ajax) {
                writeJson(response, "{\"ok\":false,\"message\":\"Không tìm thấy sản phẩm.\"}");
            } else {
                session.setAttribute("error", "Không tìm thấy sản phẩm.");
                response.sendRedirect(ctx + "/user/wishlist");
            }
            return;
        }

        boolean active = wishlistDAO.toggle(account.getId(), productId);
        String message = active ? "Đã thêm vào yêu thích" : "Đã bỏ khỏi yêu thích";
        if (ajax) {
            writeJson(response, "{\"ok\":true,\"active\":" + active + ",\"message\":\"" + message + "\"}");
            return;
        }
        session.setAttribute("msg", message);
        String referer = request.getHeader("Referer");
        if (referer != null && referer.contains(request.getServerName()) && referer.contains(ctx + "/")) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect(ctx + "/user/wishlist");
        }
    }
}
