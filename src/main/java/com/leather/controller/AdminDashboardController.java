package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.dao.OrderDAO;
import com.leather.dao.ProductDAO;
import com.leather.dao.StatsDAO;
import com.leather.dao.UserDAO;
import com.leather.model.Order;
import com.leather.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminDashboardController", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardController extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final UserDAO userDAO = new UserDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final StatsDAO statsDAO = new StatsDAO();

    private String quote(String s) {
        String t = s == null ? "" : s;
        t = t.replace("\\", "\\\\").replace("\"", "\\\"").replace("<", "\\u003c").replace(">", "\\u003e")
                .replace("\r", " ").replace("\n", " ");
        return "\"" + t + "\"";
    }

    private String numberText(double d) {
        return String.valueOf((long) Math.round(d));
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> allOrders = orderDAO.search("", "");
        List<Order> latestOrders = new ArrayList<>();
        for (int i = 0; i < allOrders.size() && i < 5; i++) {
            latestOrders.add(allOrders.get(i));
        }

        List<Product> lowStock = new ArrayList<>();
        for (Product p : productDAO.getAll()) {
            if (p.getStock() <= 5) {
                lowStock.add(p);
            }
        }

        List<Object[]> months = statsDAO.revenueByMonth(6);
        StringBuilder revenueLabels = new StringBuilder("[");
        StringBuilder revenueData = new StringBuilder("[");
        StringBuilder orderData = new StringBuilder("[");
        for (int i = 0; i < months.size(); i++) {
            Object[] m = months.get(i);
            String sep = i == 0 ? "" : ",";
            revenueLabels.append(sep).append(quote((String) m[0]));
            revenueData.append(sep).append(numberText((Double) m[1]));
            orderData.append(sep).append(m[2]);
        }
        revenueLabels.append("]");
        revenueData.append("]");
        orderData.append("]");

        Map<String, Integer> statusCount = statsDAO.countByStatus();
        StringBuilder statusLabels = new StringBuilder("[");
        StringBuilder statusData = new StringBuilder("[");
        boolean first = true;
        for (Map.Entry<String, Integer> e : statusCount.entrySet()) {
            statusLabels.append(first ? "" : ",").append(quote(e.getKey()));
            statusData.append(first ? "" : ",").append(e.getValue());
            first = false;
        }
        statusLabels.append("]");
        statusData.append("]");

        List<Object[]> categories = statsDAO.revenueByCategory();
        StringBuilder categoryLabels = new StringBuilder("[");
        StringBuilder categoryData = new StringBuilder("[");
        for (int i = 0; i < categories.size(); i++) {
            Object[] c = categories.get(i);
            String sep = i == 0 ? "" : ",";
            categoryLabels.append(sep).append(quote((String) c[0]));
            categoryData.append(sep).append(numberText((Double) c[1]));
        }
        categoryLabels.append("]");
        categoryData.append("]");

        List<Object[]> top = statsDAO.topProducts(5);
        StringBuilder topLabels = new StringBuilder("[");
        StringBuilder topData = new StringBuilder("[");
        for (int i = 0; i < top.size(); i++) {
            Object[] t = top.get(i);
            String sep = i == 0 ? "" : ",";
            topLabels.append(sep).append(quote((String) t[0]));
            topData.append(sep).append(t[1]);
        }
        topLabels.append("]");
        topData.append("]");

        request.setAttribute("productCount", productDAO.count());
        request.setAttribute("categoryCount", categoryDAO.count());
        request.setAttribute("userCount", userDAO.count());
        request.setAttribute("orderCount", orderDAO.count());
        request.setAttribute("revenue", orderDAO.revenue());
        request.setAttribute("pendingCount", statusCount.get(OrderDAO.PENDING));
        request.setAttribute("doneCount", statusCount.get(OrderDAO.DONE));
        request.setAttribute("lowStockCount", lowStock.size());
        request.setAttribute("latestOrders", latestOrders);
        request.setAttribute("lowStock", lowStock);
        request.setAttribute("topProducts", top);
        request.setAttribute("revenueLabels", revenueLabels.toString());
        request.setAttribute("revenueData", revenueData.toString());
        request.setAttribute("orderData", orderData.toString());
        request.setAttribute("statusLabels", statusLabels.toString());
        request.setAttribute("statusData", statusData.toString());
        request.setAttribute("categoryLabels", categoryLabels.toString());
        request.setAttribute("categoryData", categoryData.toString());
        request.setAttribute("topLabels", topLabels.toString());
        request.setAttribute("topData", topData.toString());
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}
