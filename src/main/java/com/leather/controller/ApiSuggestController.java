package com.leather.controller;

import com.leather.dao.ProductDAO;
import com.leather.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "ApiSuggestController", urlPatterns = {"/api/suggest"})
public class ApiSuggestController extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();

    private String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' || ch == '"') {
                sb.append('\\').append(ch);
            } else if (ch == '\n') {
                sb.append("\\n");
            } else if (ch == '\r') {
                sb.append("\\r");
            } else if (ch == '\t') {
                sb.append("\\t");
            } else if (ch < 0x20) {
                sb.append(String.format("\\u%04x", (int) ch));
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String q = request.getParameter("q");
        response.setContentType("application/json;charset=UTF-8");
        StringBuilder json = new StringBuilder("[");
        if (q != null && q.trim().length() >= 2) {
            List<Product> list = productDAO.searchPaged(q.trim(), 0, null, null, null, 0, 6);
            for (int i = 0; i < list.size(); i++) {
                Product p = list.get(i);
                if (i > 0) {
                    json.append(",");
                }
                json.append("{\"id\":").append(p.getId())
                        .append(",\"name\":\"").append(esc(p.getName())).append("\"")
                        .append(",\"price\":").append((long) p.getPrice())
                        .append(",\"image\":\"").append(esc(p.getImage())).append("\"")
                        .append(",\"category\":\"").append(esc(p.getCategoryName())).append("\"}");
            }
        }
        json.append("]");
        response.getWriter().write(json.toString());
    }
}
