package com.leather.controller;

import com.leather.dao.CouponDAO;
import com.leather.dao.ProductDAO;
import com.leather.model.CartItem;
import com.leather.model.Coupon;
import com.leather.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/user/cart")
public class CartController extends HttpServlet {

    private ProductDAO productDAO = new ProductDAO();
    private CouponDAO couponDAO = new CouponDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    private int toInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        double subtotal = 0;
        for (CartItem item : cart.values()) {
            subtotal += item.getSubtotal();
        }
        double discount = 0;
        Coupon coupon = (Coupon) session.getAttribute("coupon");
        if (coupon != null) {
            Coupon fresh = couponDAO.getByCode(coupon.getCode());
            String error = fresh == null ? "Mã giảm giá không còn tồn tại" : fresh.validate(subtotal);
            if (error != null) {
                session.removeAttribute("coupon");
                request.setAttribute("couponError", error);
                coupon = null;
            } else {
                session.setAttribute("coupon", fresh);
                coupon = fresh;
                discount = coupon.calcDiscount(subtotal);
            }
        }
        double shippingFee = 0;
        if (!cart.isEmpty() && subtotal - discount < 1000000) {
            shippingFee = 30000;
        }
        request.setAttribute("cart", cart);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("discount", discount);
        request.setAttribute("coupon", coupon);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("grandTotal", subtotal - discount + shippingFee);
        request.getRequestDispatcher("/WEB-INF/views/user/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }
        String ctx = request.getContextPath();
        int productId = toInt(request.getParameter("productId"), 0);

        if (action.equals("add")) {
            boolean ajax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));
            int quantity = toInt(request.getParameter("quantity"), 1);
            if (quantity < 1) {
                quantity = 1;
            }
            boolean ok = false;
            String message;
            Product p = productDAO.getById(productId);
            if (p == null) {
                message = "Sản phẩm không tồn tại";
                session.setAttribute("error", message);
            } else if (p.getStock() <= 0) {
                message = "Sản phẩm \"" + p.getName() + "\" đã hết hàng";
                session.setAttribute("error", message);
            } else {
                ok = true;
                CartItem existing = cart.get(productId);
                int current = existing == null ? 0 : existing.getQuantity();
                int total = current + quantity;
                if (total > p.getStock()) {
                    total = p.getStock();
                    message = "Chỉ còn " + p.getStock() + " sản phẩm trong kho";
                    session.setAttribute("error", message);
                } else {
                    message = "Đã thêm " + p.getName() + " vào giỏ hàng";
                    session.setAttribute("msg", message);
                }
                cart.put(productId, new CartItem(p, total));
            }
            if (ajax) {
                session.removeAttribute("msg");
                session.removeAttribute("error");
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"ok\":" + ok + ",\"message\":\"" + escapeJson(message) + "\",\"count\":" + cart.size() + "}");
                return;
            }
            String referer = request.getHeader("Referer");
            if (referer != null && !referer.isEmpty() && referer.contains(ctx + "/") && !referer.contains("/user/cart")) {
                response.sendRedirect(referer);
            } else {
                response.sendRedirect(ctx + "/user/cart");
            }
            return;
        }

        if (action.equals("coupon")) {
            double subtotal = 0;
            for (CartItem item : cart.values()) {
                subtotal += item.getSubtotal();
            }
            String code = request.getParameter("code");
            Coupon coupon = couponDAO.getByCode(code);
            if (code == null || code.trim().isEmpty()) {
                session.setAttribute("error", "Vui lòng nhập mã giảm giá");
            } else if (cart.isEmpty()) {
                session.setAttribute("error", "Giỏ hàng đang trống");
            } else if (coupon == null) {
                session.setAttribute("error", "Mã giảm giá không tồn tại");
            } else {
                String error = coupon.validate(subtotal);
                if (error != null) {
                    session.setAttribute("error", error);
                } else {
                    session.setAttribute("coupon", coupon);
                    session.setAttribute("msg", "Đã áp dụng mã " + coupon.getCode() + " (-" + Coupon.formatMoney(coupon.calcDiscount(subtotal)) + ")");
                }
            }
            response.sendRedirect(ctx + "/user/cart");
            return;
        }

        if (action.equals("removeCoupon")) {
            session.removeAttribute("coupon");
            session.setAttribute("msg", "Đã bỏ mã giảm giá");
            response.sendRedirect(ctx + "/user/cart");
            return;
        }

        if (action.equals("update")) {
            int quantity = toInt(request.getParameter("quantity"), 0);
            CartItem item = cart.get(productId);
            if (item != null) {
                if (quantity <= 0) {
                    cart.remove(productId);
                } else {
                    Product p = productDAO.getById(productId);
                    if (p == null) {
                        cart.remove(productId);
                        session.setAttribute("error", "Sản phẩm không còn tồn tại");
                    } else {
                        if (quantity > p.getStock()) {
                            quantity = p.getStock();
                            session.setAttribute("error", "Chỉ còn " + p.getStock() + " sản phẩm trong kho");
                        } else {
                            session.setAttribute("msg", "Đã cập nhật giỏ hàng");
                        }
                        if (quantity <= 0) {
                            cart.remove(productId);
                        } else {
                            cart.put(productId, new CartItem(p, quantity));
                        }
                    }
                }
            }
        } else if (action.equals("remove")) {
            cart.remove(productId);
            session.setAttribute("msg", "Đã xóa sản phẩm khỏi giỏ hàng");
        } else if (action.equals("clear")) {
            cart.clear();
            session.removeAttribute("coupon");
            session.setAttribute("msg", "Đã xóa toàn bộ giỏ hàng");
        }
        response.sendRedirect(ctx + "/user/cart");
    }
}
