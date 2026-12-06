package com.leather.controller;

import com.leather.dao.OrderDAO;
import com.leather.model.Order;
import com.leather.model.OrderItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@WebServlet(name = "AdminOrderController", urlPatterns = {"/admin/orders"})
public class AdminOrderController extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

    private int parseInt(String s, int defaultValue) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private List<String> statusList() {
        List<String> list = new ArrayList<>();
        list.add(OrderDAO.PENDING);
        list.add(OrderDAO.SHIPPING);
        list.add(OrderDAO.DONE);
        list.add(OrderDAO.CANCELLED);
        return list;
    }

    private String csv(String s) {
        String t = s == null ? "" : s;
        return "\"" + t.replace("\"", "\"\"") + "\"";
    }

    private String money(double d) {
        return String.valueOf((long) Math.round(d));
    }

    private void exportCsv(List<Order> orders, HttpServletResponse response) throws IOException {
        String fileName = "don-hang-" + new SimpleDateFormat("yyyyMMdd-HHmm").format(new Date()) + ".csv";
        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        PrintWriter out = response.getWriter();
        out.print("\uFEFF");
        String[] header = {"Mã đơn", "Ngày đặt", "Khách hàng", "Tài khoản", "SĐT", "Địa chỉ", "Tạm tính",
            "Giảm giá", "Mã giảm giá", "Tổng tiền", "Trạng thái", "Số sản phẩm"};
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < header.length; i++) {
            line.append(i == 0 ? "" : ",").append(csv(header[i]));
        }
        out.print(line + "\r\n");
        for (Order o : orders) {
            double subtotal = 0;
            int quantity = 0;
            for (OrderItem item : orderDAO.getItems(o.getId())) {
                subtotal += item.getSubtotal();
                quantity += item.getQuantity();
            }
            String[] fields = {
                String.valueOf(o.getId()),
                o.getCreatedAt() == null ? "" : dateFormat.format(o.getCreatedAt()),
                o.getFullName(),
                o.getUsername(),
                o.getPhone(),
                o.getAddress(),
                money(subtotal),
                money(o.getDiscount()),
                o.getCouponCode(),
                money(o.getTotal()),
                o.getStatus(),
                String.valueOf(quantity)
            };
            line = new StringBuilder();
            for (int i = 0; i < fields.length; i++) {
                line.append(i == 0 ? "" : ",").append(csv(fields[i]));
            }
            out.print(line + "\r\n");
        }
        out.flush();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        request.setAttribute("statuses", statusList());

        if ("view".equals(action)) {
            Order order = orderDAO.getById(parseInt(request.getParameter("id"), 0));
            if (order == null) {
                request.getSession().setAttribute("error", "Không tìm thấy đơn hàng.");
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            }
            request.setAttribute("order", order);
            request.getRequestDispatcher("/WEB-INF/views/admin/order-detail.jsp").forward(request, response);
            return;
        }

        String q = request.getParameter("q");
        String status = request.getParameter("status");
        if (q == null) {
            q = "";
        }
        if (status == null) {
            status = "";
        }
        List<Order> orders = orderDAO.search(q, status);

        if ("export".equals(action)) {
            exportCsv(orders, response);
            return;
        }

        double sum = 0;
        for (Order o : orders) {
            sum += o.getTotal();
        }
        request.setAttribute("orders", orders);
        request.setAttribute("orderSum", sum);
        request.setAttribute("exportUrl", request.getContextPath() + "/admin/orders?action=export&q="
                + URLEncoder.encode(q, "UTF-8") + "&status=" + URLEncoder.encode(status, "UTF-8"));
        request.setAttribute("q", q);
        request.setAttribute("status", status);
        request.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String ctx = request.getContextPath();
        String action = request.getParameter("action");
        int id = parseInt(request.getParameter("id"), 0);

        if ("status".equals(action)) {
            String status = request.getParameter("status");
            if (status != null && statusList().contains(status)) {
                if (orderDAO.updateStatus(id, status)) {
                    session.setAttribute("msg", "Đã cập nhật trạng thái đơn hàng #" + id + ".");
                } else {
                    session.setAttribute("error", "Cập nhật trạng thái thất bại.");
                }
            } else {
                session.setAttribute("error", "Trạng thái không hợp lệ.");
            }
            response.sendRedirect(ctx + "/admin/orders?action=view&id=" + id);
            return;
        }

        if ("delete".equals(action)) {
            if (orderDAO.delete(id)) {
                session.setAttribute("msg", "Đã xóa đơn hàng #" + id + ".");
            } else {
                session.setAttribute("error", "Xóa đơn hàng thất bại.");
            }
        }
        response.sendRedirect(ctx + "/admin/orders");
    }
}
