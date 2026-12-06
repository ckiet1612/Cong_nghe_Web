package com.leather.controller;

import com.leather.dao.OrderDAO;
import com.leather.model.Order;
import com.leather.model.OrderItem;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/user/order")
public class OrderDetailController extends HttpServlet {

    private OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        int id = 0;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (Exception e) {
            id = 0;
        }
        Order order = orderDAO.getById(id);
        if (order == null || (order.getUserId() != account.getId() && !account.isAdmin())) {
            session.setAttribute("error", "Không tìm thấy đơn hàng");
            response.sendRedirect(request.getContextPath() + "/user/orders");
            return;
        }
        double orderSubtotal = 0;
        for (OrderItem item : order.getItems()) {
            orderSubtotal += item.getSubtotal();
        }
        boolean bankTransfer = order.getNote() != null && order.getNote().startsWith("[Chuyển khoản]");
        request.setAttribute("orderSubtotal", orderSubtotal);
        request.setAttribute("shippingFee", order.getTotal() - orderSubtotal + order.getDiscount());
        request.setAttribute("bankTransfer", bankTransfer);
        request.setAttribute("order", order);
        request.setAttribute("ownOrder", order.getUserId() == account.getId());
        request.getRequestDispatcher("/WEB-INF/views/user/order-detail.jsp").forward(request, response);
    }
}
