package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.leather.dao.WishlistDAO;
import com.leather.model.User;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

@WebServlet(name = "HomeController", urlPatterns = {"/home", ""})
public class HomeController extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User account = (User) request.getSession().getAttribute("account");
        Set<Integer> wishIds = new HashSet<>();
        if (account != null) {
            wishIds = new WishlistDAO().getProductIds(account.getId());
        }
        request.setAttribute("wishIds", wishIds);
        request.setAttribute("categories", categoryDAO.getAll());
        request.setAttribute("latest", productDAO.getLatest(8));
        request.getRequestDispatcher("/WEB-INF/views/public/home.jsp").forward(request, response);
    }
}
