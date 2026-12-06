package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.dao.ProductDAO;
import com.leather.dao.WishlistDAO;
import com.leather.model.Product;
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

@WebServlet(name = "SearchController", urlPatterns = {"/search"})
public class SearchController extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    private Double parsePrice(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        try {
            double v = Double.parseDouble(s.trim());
            if (v < 0) {
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        if (q != null) {
            q = q.trim();
        }
        if (q != null && q.isEmpty()) {
            q = null;
        }
        int categoryId = 0;
        try {
            categoryId = Integer.parseInt(request.getParameter("category"));
        } catch (NumberFormatException e) {
            categoryId = 0;
        }
        Double min = parsePrice(request.getParameter("min"));
        Double max = parsePrice(request.getParameter("max"));
        String sort = request.getParameter("sort");
        if (sort != null && sort.trim().isEmpty()) {
            sort = null;
        }

        boolean searched = q != null || categoryId > 0 || min != null || max != null;
        int perPage = 9;
        int totalItems = 0;
        int totalPages = 1;
        int page = 1;
        List<Product> products;
        if (searched) {
            totalItems = productDAO.countSearch(q, categoryId, min, max);
            totalPages = Math.max(1, (totalItems + perPage - 1) / perPage);
            try {
                page = Integer.parseInt(request.getParameter("page"));
            } catch (NumberFormatException e) {
                page = 1;
            }
            page = Math.max(1, Math.min(page, totalPages));
            products = productDAO.searchPaged(q, categoryId, min, max, sort, (page - 1) * perPage, perPage);
        } else {
            products = productDAO.getLatest(8);
            totalItems = products.size();
        }

        User account = (User) request.getSession().getAttribute("account");
        Set<Integer> wishIds = new HashSet<>();
        if (account != null) {
            wishIds = new WishlistDAO().getProductIds(account.getId());
        }
        request.setAttribute("wishIds", wishIds);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.setAttribute("perPage", perPage);

        request.setAttribute("categories", categoryDAO.getAll());
        request.setAttribute("products", products);
        request.setAttribute("searched", searched);
        request.setAttribute("q", q);
        request.setAttribute("categoryId", categoryId);
        request.setAttribute("min", min == null ? "" : request.getParameter("min").trim());
        request.setAttribute("max", max == null ? "" : request.getParameter("max").trim());
        request.setAttribute("sort", sort);
        request.getRequestDispatcher("/WEB-INF/views/public/search.jsp").forward(request, response);
    }
}
