package com.leather.controller;

import com.leather.dao.ProductDAO;
import com.leather.dao.ReviewDAO;
import com.leather.model.Review;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "ReviewController", urlPatterns = {"/user/review"})
public class ReviewController extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ProductDAO productDAO = new ProductDAO();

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
        response.sendRedirect(request.getContextPath() + "/products");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        String action = request.getParameter("action");
        int productId = parseInt(request.getParameter("productId"), 0);

        if (productDAO.getById(productId) == null) {
            session.setAttribute("error", "Không tìm thấy sản phẩm.");
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }
        String back = request.getContextPath() + "/product?id=" + productId + "#reviews";

        if ("save".equals(action)) {
            int rating = parseInt(request.getParameter("rating"), 0);
            String comment = request.getParameter("comment");
            if (comment == null) {
                comment = "";
            }
            comment = comment.trim();
            if (rating < 1 || rating > 5) {
                session.setAttribute("error", "Vui lòng chọn số sao từ 1 đến 5.");
            } else if (comment.length() > 1000) {
                session.setAttribute("error", "Nội dung đánh giá tối đa 1000 ký tự.");
            } else if (!reviewDAO.hasPurchased(account.getId(), productId)) {
                session.setAttribute("error", "Chỉ khách hàng đã mua và nhận sản phẩm mới có thể đánh giá.");
            } else {
                Review r = new Review();
                r.setProductId(productId);
                r.setUserId(account.getId());
                r.setRating(rating);
                r.setComment(comment);
                if (reviewDAO.save(r)) {
                    session.setAttribute("msg", "Cảm ơn bạn đã đánh giá sản phẩm.");
                } else {
                    session.setAttribute("error", "Không lưu được đánh giá, vui lòng thử lại.");
                }
            }
        } else if ("delete".equals(action)) {
            int id = parseInt(request.getParameter("id"), 0);
            if (reviewDAO.deleteByUser(id, account.getId())) {
                session.setAttribute("msg", "Đã xóa đánh giá của bạn.");
            } else {
                session.setAttribute("error", "Không xóa được đánh giá.");
            }
        }
        response.sendRedirect(back);
    }
}
