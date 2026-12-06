package com.leather.controller;

import com.leather.dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AdminReviewController", urlPatterns = {"/admin/reviews"})
public class AdminReviewController extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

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
        if (q == null) {
            q = "";
        }
        int rating = parseInt(request.getParameter("rating"), 0);
        request.setAttribute("reviews", reviewDAO.search(q, rating));
        request.setAttribute("q", q);
        request.setAttribute("rating", rating);
        request.getRequestDispatcher("/WEB-INF/views/admin/reviews.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String ctx = request.getContextPath();
        if ("delete".equals(request.getParameter("action"))) {
            int id = parseInt(request.getParameter("id"), 0);
            if (reviewDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa đánh giá.");
            } else {
                session.setAttribute("error", "Không xóa được đánh giá.");
            }
        }
        String referer = request.getHeader("Referer");
        if (referer != null && referer.contains(request.getServerName()) && referer.contains(ctx + "/product")) {
            response.sendRedirect(referer.contains("#") ? referer : referer + "#reviews");
        } else {
            response.sendRedirect(ctx + "/admin/reviews");
        }
    }
}
