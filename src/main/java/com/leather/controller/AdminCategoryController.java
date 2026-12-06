package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.model.Category;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "AdminCategoryController", urlPatterns = {"/admin/categories"})
public class AdminCategoryController extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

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
        if ("edit".equals(request.getParameter("action"))) {
            Category c = categoryDAO.getById(parseInt(request.getParameter("id"), 0));
            if (c == null) {
                request.getSession().setAttribute("error", "Không tìm thấy danh mục.");
                response.sendRedirect(request.getContextPath() + "/admin/categories");
                return;
            }
            request.setAttribute("editCategory", c);
        }
        request.setAttribute("categories", categoryDAO.getAll());
        request.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        if (action.equals("add") || action.equals("edit")) {
            String name = request.getParameter("name");
            String description = request.getParameter("description");
            if (name == null || name.trim().isEmpty()) {
                session.setAttribute("error", "Vui lòng nhập tên danh mục.");
                if (action.equals("edit")) {
                    response.sendRedirect(request.getContextPath() + "/admin/categories?action=edit&id=" + parseInt(request.getParameter("id"), 0));
                    return;
                }
            } else {
                Category c = new Category();
                c.setName(name.trim());
                c.setDescription(description == null ? "" : description.trim());
                if (action.equals("add")) {
                    if (categoryDAO.insert(c)) {
                        session.setAttribute("msg", "Đã thêm danh mục mới.");
                    } else {
                        session.setAttribute("error", "Thêm danh mục thất bại (tên có thể đã tồn tại).");
                    }
                } else {
                    c.setId(parseInt(request.getParameter("id"), 0));
                    if (categoryDAO.update(c)) {
                        session.setAttribute("msg", "Đã cập nhật danh mục.");
                    } else {
                        session.setAttribute("error", "Cập nhật danh mục thất bại.");
                    }
                }
            }
        } else if (action.equals("delete")) {
            int id = parseInt(request.getParameter("id"), 0);
            if (categoryDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa danh mục.");
            } else {
                session.setAttribute("error", "Không thể xóa danh mục đang có sản phẩm");
            }
        }
        response.sendRedirect(request.getContextPath() + "/admin/categories");
    }
}
