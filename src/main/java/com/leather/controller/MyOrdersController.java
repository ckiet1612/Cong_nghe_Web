package com.leather.controller;

import com.leather.dao.OrderDAO;
import com.leather.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/user/orders")
public class MyOrdersController extends HttpServlet {

    private OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User account = (User) request.getSession().getAttribute("account");
        request.setAttribute("orders", orderDAO.getByUser(account.getId()));
        request.getRequestDispatcher("/WEB-INF/views/user/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User account = (User) session.getAttribute("account");
        String action = request.getParameter("action");
        if ("cancel".equals(action)) {
            int id = 0;
            try {
                id = Integer.parseInt(request.getParameter("id"));
            } catch (Exception e) {
                id = 0;
            }
            if (orderDAO.cancelByUser(id, account.getId())) {
                session.setAttribute("msg", "Đã hủy đơn hàng #" + id);
            } else {
                session.setAttribute("error", "Không thể hủy đơn hàng này");
            }
        }
        response.sendRedirect(request.getContextPath() + "/user/orders");
    }
}
