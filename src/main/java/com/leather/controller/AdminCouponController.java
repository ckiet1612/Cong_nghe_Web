package com.leather.controller;

import com.leather.dao.CouponDAO;
import com.leather.model.Coupon;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;

@WebServlet(name = "AdminCouponController", urlPatterns = {"/admin/coupons"})
public class AdminCouponController extends HttpServlet {

    private final CouponDAO couponDAO = new CouponDAO();

    private int parseInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private double parseDouble(String s, double defaultValue) {
        try {
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("edit".equals(request.getParameter("action"))) {
            Coupon c = couponDAO.getById(parseInt(request.getParameter("id"), 0));
            if (c == null) {
                request.getSession().setAttribute("error", "Không tìm thấy mã giảm giá.");
                response.sendRedirect(request.getContextPath() + "/admin/coupons");
                return;
            }
            request.setAttribute("editCoupon", c);
        }
        String q = request.getParameter("q");
        q = q == null ? "" : q.trim();
        request.setAttribute("q", q);
        request.setAttribute("coupons", couponDAO.getAll(q));
        request.getRequestDispatcher("/WEB-INF/views/admin/coupons.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String ctx = request.getContextPath();
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }
        int id = parseInt(request.getParameter("id"), 0);

        if (action.equals("toggle")) {
            if (couponDAO.toggleActive(id)) {
                session.setAttribute("msg", "Đã đổi trạng thái mã giảm giá.");
            } else {
                session.setAttribute("error", "Không tìm thấy mã giảm giá.");
            }
        } else if (action.equals("delete")) {
            if (couponDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa mã giảm giá.");
            } else {
                session.setAttribute("error", "Xóa mã giảm giá thất bại.");
            }
        } else if (action.equals("add") || action.equals("edit")) {
            String back = action.equals("edit") ? ctx + "/admin/coupons?action=edit&id=" + id : ctx + "/admin/coupons";
            String code = request.getParameter("code");
            code = code == null ? "" : code.trim().toUpperCase();
            int percent = parseInt(request.getParameter("discountPercent"), -1);
            double maxDiscount = parseDouble(request.getParameter("maxDiscount"), -1);
            double minOrder = parseDouble(request.getParameter("minOrder"), -1);
            int quantity = parseInt(request.getParameter("quantity"), -1);
            Date expiredAt = null;
            try {
                expiredAt = Date.valueOf(request.getParameter("expiredAt").trim());
            } catch (Exception e) {
                expiredAt = null;
            }
            boolean active = request.getParameter("active") != null;

            String error = null;
            if (!code.matches("[A-Z0-9]{3,30}")) {
                error = "Mã giảm giá gồm 3-30 ký tự chữ hoa hoặc số, không có khoảng trắng.";
            } else if (couponDAO.existsCode(code, action.equals("edit") ? id : 0)) {
                error = "Mã giảm giá đã tồn tại.";
            } else if (percent < 1 || percent > 90) {
                error = "Phần trăm giảm phải từ 1 đến 90.";
            } else if (maxDiscount < 0) {
                error = "Giảm tối đa phải lớn hơn hoặc bằng 0.";
            } else if (minOrder < 0) {
                error = "Đơn tối thiểu phải lớn hơn hoặc bằng 0.";
            } else if (quantity < 0) {
                error = "Số lượng phải lớn hơn hoặc bằng 0.";
            } else if (expiredAt == null) {
                error = "Vui lòng chọn hạn dùng hợp lệ.";
            }
            if (error != null) {
                session.setAttribute("error", error);
                response.sendRedirect(back);
                return;
            }

            Coupon c = new Coupon();
            c.setId(id);
            c.setCode(code);
            c.setDiscountPercent(percent);
            c.setMaxDiscount(maxDiscount);
            c.setMinOrder(minOrder);
            c.setQuantity(quantity);
            c.setExpiredAt(expiredAt);
            c.setActive(active);
            if (action.equals("add")) {
                if (couponDAO.insert(c)) {
                    session.setAttribute("msg", "Đã thêm mã giảm giá " + code + ".");
                } else {
                    session.setAttribute("error", "Thêm mã giảm giá thất bại.");
                }
            } else {
                if (couponDAO.update(c)) {
                    session.setAttribute("msg", "Đã cập nhật mã giảm giá " + code + ".");
                } else {
                    session.setAttribute("error", "Cập nhật mã giảm giá thất bại.");
                }
            }
        }
        response.sendRedirect(ctx + "/admin/coupons");
    }
}
