package com.leather.controller;

import com.leather.dao.ProductDAO;
import com.leather.dao.ReviewDAO;
import com.leather.dao.WishlistDAO;
import com.leather.model.Product;
import com.leather.model.Review;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ProductDetailController", urlPatterns = {"/product"})
public class ProductDetailController extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = 0;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            response.sendError(404);
            return;
        }
        Product product = productDAO.getById(id);
        if (product == null) {
            response.sendError(404);
            return;
        }
        request.setAttribute("product", product);
        request.setAttribute("related", productDAO.getRelated(product.getCategoryId(), product.getId(), 4));
        request.setAttribute("reviews", reviewDAO.getByProduct(id));
        request.setAttribute("ratingCounts", reviewDAO.getRatingCounts(id));

        boolean inWishlist = false;
        boolean canReview = false;
        Review myReview = null;
        User account = (User) request.getSession().getAttribute("account");
        if (account != null) {
            inWishlist = wishlistDAO.exists(account.getId(), id);
            canReview = reviewDAO.hasPurchased(account.getId(), id);
            myReview = reviewDAO.findByUserAndProduct(account.getId(), id);
        }
        request.setAttribute("inWishlist", inWishlist);
        request.setAttribute("canReview", canReview);
        request.setAttribute("myReview", myReview);
        request.getRequestDispatcher("/WEB-INF/views/public/product-detail.jsp").forward(request, response);
    }
}
