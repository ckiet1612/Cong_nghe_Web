package com.leather.controller;

import com.leather.dao.CategoryDAO;
import com.leather.dao.ProductDAO;
import com.leather.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@WebServlet(name = "AdminProductController", urlPatterns = {"/admin/products"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class AdminProductController extends HttpServlet {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private static final int PAGE_SIZE = 10;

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
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        if (action.equals("add")) {
            request.setAttribute("product", new Product());
            request.setAttribute("categories", categoryDAO.getAll());
            request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
        } else if (action.equals("edit")) {
            Product p = productDAO.getById(parseInt(request.getParameter("id"), 0));
            if (p == null) {
                request.getSession().setAttribute("error", "Không tìm thấy sản phẩm.");
                response.sendRedirect(request.getContextPath() + "/admin/products");
                return;
            }
            request.setAttribute("product", p);
            request.setAttribute("categories", categoryDAO.getAll());
            request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
        } else {
            String q = request.getParameter("q");
            int category = parseInt(request.getParameter("category"), 0);
            List<Product> all = productDAO.search(q, category, null, null, null);
            int total = all.size();
            int totalPages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
            if (totalPages < 1) {
                totalPages = 1;
            }
            int pageNo = parseInt(request.getParameter("page"), 1);
            if (pageNo < 1) {
                pageNo = 1;
            }
            if (pageNo > totalPages) {
                pageNo = totalPages;
            }
            int from = (pageNo - 1) * PAGE_SIZE;
            int to = Math.min(from + PAGE_SIZE, total);
            List<Product> pageList = new ArrayList<>(all.subList(from, to));
            String base = request.getContextPath() + "/admin/products?category=" + category
                    + "&q=" + java.net.URLEncoder.encode(q == null ? "" : q, "UTF-8") + "&page=";
            request.setAttribute("products", pageList);
            request.setAttribute("categories", categoryDAO.getAll());
            request.setAttribute("q", q == null ? "" : q);
            request.setAttribute("category", category);
            request.setAttribute("total", total);
            request.setAttribute("from", total == 0 ? 0 : from + 1);
            request.setAttribute("to", to);
            request.setAttribute("pageNo", pageNo);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("pageBase", base);
            request.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = request.getParameter("action");
        String ctx = request.getContextPath();
        if (action == null) {
            String type = request.getContentType();
            if (type != null && type.startsWith("multipart/")) {
                session.setAttribute("error", "Ảnh vượt quá 5MB hoặc dữ liệu tải lên không hợp lệ.");
            }
            response.sendRedirect(ctx + "/admin/products");
            return;
        }

        if (action.equals("delete")) {
            int id = parseInt(request.getParameter("id"), 0);
            if (productDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa sản phẩm.");
            } else {
                session.setAttribute("error", "Không thể xóa sản phẩm (có thể sản phẩm đã nằm trong đơn hàng).");
            }
            response.sendRedirect(ctx + "/admin/products");
            return;
        }

        if (!action.equals("add") && !action.equals("edit")) {
            response.sendRedirect(ctx + "/admin/products");
            return;
        }

        String uploadError = null;
        Part filePart = null;
        String contentType = request.getContentType();
        if (contentType != null && contentType.startsWith("multipart/")) {
            try {
                filePart = request.getPart("imageFile");
            } catch (IllegalStateException e) {
                uploadError = "Ảnh vượt quá 5MB.";
            }
        }

        String name = request.getParameter("name");
        String priceText = request.getParameter("price");
        String stockText = request.getParameter("stock");
        int categoryId = parseInt(request.getParameter("categoryId"), 0);

        Product p = new Product();
        p.setId(parseInt(request.getParameter("id"), 0));
        p.setName(name == null ? "" : name.trim());
        p.setCategoryId(categoryId);
        p.setMaterial(request.getParameter("material"));
        p.setColor(request.getParameter("color"));
        p.setImage(request.getParameter("image"));
        p.setDescription(request.getParameter("description"));

        double price = 0;
        try {
            price = Double.parseDouble(priceText.trim());
        } catch (Exception e) {
            price = 0;
        }
        int stock = -1;
        try {
            stock = Integer.parseInt(stockText.trim());
        } catch (Exception e) {
            stock = -1;
        }
        p.setPrice(price);
        p.setStock(stock < 0 ? 0 : stock);

        boolean hasFile = filePart != null && filePart.getSize() > 0;
        String ext = "";
        String error = uploadError;
        if (error == null && hasFile) {
            String submitted = filePart.getSubmittedFileName();
            String lower = submitted == null ? "" : submitted.toLowerCase();
            ext = lower.contains(".") ? lower.substring(lower.lastIndexOf(".") + 1) : "";
            String type = filePart.getContentType();
            boolean typeOk = "image/jpeg".equals(type) || "image/png".equals(type) || "image/webp".equals(type);
            boolean extOk = ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || ext.equals("webp");
            if (!typeOk || !extOk) {
                error = "Chỉ chấp nhận ảnh JPG, PNG hoặc WEBP.";
            }
        }
        if (error == null && p.getName().isEmpty()) {
            error = "Vui lòng nhập tên sản phẩm.";
        }
        if (error == null && categoryId <= 0) {
            error = "Vui lòng chọn danh mục.";
        }
        if (error == null && price <= 0) {
            error = "Giá phải là số lớn hơn 0.";
        }
        if (error == null && stock < 0) {
            error = "Tồn kho phải là số nguyên không âm.";
        }

        if (error == null && hasFile) {
            File dir = new File(System.getProperty("user.home") + "/leather-shop-uploads");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String fileName = UUID.randomUUID() + "." + ext;
            try {
                filePart.write(new File(dir, fileName).getAbsolutePath());
                p.setImage(ctx + "/uploads/" + fileName);
            } catch (IOException e) {
                error = "Không thể lưu ảnh tải lên, vui lòng thử lại.";
            }
        }

        if (error == null && action.equals("edit") && productDAO.getById(p.getId()) == null) {
            session.setAttribute("error", "Không tìm thấy sản phẩm.");
            response.sendRedirect(ctx + "/admin/products");
            return;
        }

        if (error == null) {
            boolean ok;
            if (action.equals("add")) {
                ok = productDAO.insert(p);
            } else {
                ok = productDAO.update(p);
            }
            if (ok) {
                session.setAttribute("msg", action.equals("add") ? "Đã thêm sản phẩm mới." : "Đã cập nhật sản phẩm.");
                response.sendRedirect(ctx + "/admin/products");
                return;
            }
            error = "Lưu sản phẩm thất bại, vui lòng thử lại.";
        }

        request.setAttribute("error", error);
        request.setAttribute("product", p);
        request.setAttribute("categories", categoryDAO.getAll());
        request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
    }
}
