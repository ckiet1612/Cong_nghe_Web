package com.leather.controller;

import com.leather.dao.CouponDAO;
import com.leather.dao.OrderDAO;
import com.leather.model.CartItem;
import com.leather.model.Coupon;
import com.leather.model.Order;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;

@WebServlet("/user/checkout")
public class CheckoutController extends HttpServlet {

    private OrderDAO orderDAO = new OrderDAO();
    private CouponDAO couponDAO = new CouponDAO();

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        return (Map<Integer, CartItem>) session.getAttribute("cart");
    }

    private double getSubtotal(Map<Integer, CartItem> cart) {
        double subtotal = 0;
        for (CartItem item : cart.values()) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    private Coupon loadCoupon(HttpSession session, double subtotal) {
        Coupon coupon = (Coupon) session.getAttribute("coupon");
        if (coupon == null) {
            return null;
        }
        Coupon fresh = couponDAO.getByCode(coupon.getCode());
        String error = fresh == null ? "Mã giảm giá không còn tồn tại" : fresh.validate(subtotal);
        if (error != null) {
            session.removeAttribute("coupon");
            session.setAttribute("error", error);
            return null;
        }
        session.setAttribute("coupon", fresh);
        return fresh;
    }

    private double getShippingFee(double subtotal, double discount) {
        return subtotal - discount >= 1000000 ? 0 : 30000;
    }

    private void setTotals(HttpServletRequest request, Map<Integer, CartItem> cart, Coupon coupon) {
        double subtotal = getSubtotal(cart);
        double discount = coupon == null ? 0 : coupon.calcDiscount(subtotal);
        double shippingFee = getShippingFee(subtotal, discount);
        request.setAttribute("cart", cart);
        request.setAttribute("subtotal", subtotal);
        request.setAttribute("discount", discount);
        request.setAttribute("coupon", coupon);
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("grandTotal", subtotal - discount + shippingFee);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        if (cart == null || cart.isEmpty()) {
            session.setAttribute("error", "Giỏ hàng của bạn đang trống");
            response.sendRedirect(request.getContextPath() + "/user/cart");
            return;
        }
        boolean hadCoupon = session.getAttribute("coupon") != null;
        Coupon coupon = loadCoupon(session, getSubtotal(cart));
        if (hadCoupon && coupon == null) {
            response.sendRedirect(request.getContextPath() + "/user/cart");
            return;
        }
        User account = (User) session.getAttribute("account");
        request.setAttribute("fullName", account.getFullName());
        request.setAttribute("phone", account.getPhone());
        request.setAttribute("address", account.getAddress());
        request.setAttribute("payment", "cod");
        setTotals(request, cart, coupon);
        request.getRequestDispatcher("/WEB-INF/views/user/checkout.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        Map<Integer, CartItem> cart = getCart(session);
        if (cart == null || cart.isEmpty()) {
            session.setAttribute("error", "Giỏ hàng của bạn đang trống");
            response.sendRedirect(request.getContextPath() + "/user/cart");
            return;
        }
        boolean hadCoupon = session.getAttribute("coupon") != null;
        Coupon coupon = loadCoupon(session, getSubtotal(cart));
        if (hadCoupon && coupon == null) {
            response.sendRedirect(request.getContextPath() + "/user/cart");
            return;
        }
        User account = (User) session.getAttribute("account");
        String fullName = request.getParameter("fullName");
        String phone = request.getParameter("phone");
        String address = request.getParameter("address");
        String note = request.getParameter("note");
        String payment = request.getParameter("payment");
        fullName = fullName == null ? "" : fullName.trim();
        phone = phone == null ? "" : phone.trim();
        address = address == null ? "" : address.trim();
        note = note == null ? "" : note.trim();
        payment = "bank".equals(payment) ? "bank" : "cod";

        String error = null;
        if (fullName.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            error = "Vui lòng nhập đầy đủ họ tên, số điện thoại và địa chỉ";
        } else if (!phone.matches("\\d{9,11}")) {
            error = "Số điện thoại phải gồm 9 đến 11 chữ số";
        }
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("fullName", fullName);
            request.setAttribute("phone", phone);
            request.setAttribute("address", address);
            request.setAttribute("note", note);
            request.setAttribute("payment", payment);
            setTotals(request, cart, coupon);
            request.getRequestDispatcher("/WEB-INF/views/user/checkout.jsp").forward(request, response);
            return;
        }

        double subtotal = getSubtotal(cart);
        double discount = coupon == null ? 0 : coupon.calcDiscount(subtotal);
        double shippingFee = getShippingFee(subtotal, discount);

        if (payment.equals("bank")) {
            note = "[Chuyển khoản] " + note;
        }

        Order order = new Order();
        order.setUserId(account.getId());
        order.setFullName(fullName);
        order.setPhone(phone);
        order.setAddress(address);
        order.setNote(note);
        order.setDiscount(discount);
        order.setCouponCode(coupon == null ? null : coupon.getCode());
        order.setTotal(subtotal - discount + shippingFee);

        int orderId = orderDAO.create(order, cart.values());
        if (orderId == 0) {
            session.setAttribute("error", "Một số sản phẩm không đủ hàng hoặc mã giảm giá đã hết lượt, vui lòng kiểm tra lại.");
            response.sendRedirect(request.getContextPath() + "/user/cart");
            return;
        }
        cart.clear();
        session.removeAttribute("coupon");
        session.setAttribute("msg", "Đặt hàng thành công! Mã đơn #" + orderId);
        response.sendRedirect(request.getContextPath() + "/user/order?id=" + orderId);
    }
}
