package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.dao.ProductDAO;
import com.leather.dao.WishlistDAO;
import com.leather.model.Category;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet(name = "ProductListController", urlPatterns = {"/products"})
public class ProductListController extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int categoryId = 0;
        try {
            categoryId = Integer.parseInt(request.getParameter("category"));
        } catch (NumberFormatException e) {
            categoryId = 0;
        }
        String sort = request.getParameter("sort");
        if (sort != null && sort.trim().isEmpty()) {
            sort = null;
        }

        List<Category> categories = categoryDAO.getAll();
        String categoryName = null;
        for (Category c : categories) {
            if (c.getId() == categoryId) {
                categoryName = c.getName();
            }
        }
        if (categoryName == null) {
            categoryId = 0;
        }

        int perPage = 9;
        int totalItems = productDAO.countSearch(null, categoryId, null, null);
        int totalPages = Math.max(1, (totalItems + perPage - 1) / perPage);
        int page = 1;
        try {
            page = Integer.parseInt(request.getParameter("page"));
        } catch (NumberFormatException e) {
            page = 1;
        }
        page = Math.max(1, Math.min(page, totalPages));

        User account = (User) request.getSession().getAttribute("account");
        Set<Integer> wishIds = new HashSet<>();
        if (account != null) {
            wishIds = new WishlistDAO().getProductIds(account.getId());
        }

        request.setAttribute("categories", categories);
        request.setAttribute("products", productDAO.searchPaged(null, categoryId, null, null, sort, (page - 1) * perPage, perPage));
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("perPage", perPage);
        request.setAttribute("wishIds", wishIds);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("categoryName", categoryName);
        request.setAttribute("sort", sort);
        request.getRequestDispatcher("/WEB-INF/views/public/products.jsp").forward(request, response);
    }
}
