package com.leather.dao;

import com.leather.model.CartItem;
import com.leather.model.Order;
import com.leather.model.OrderItem;
import com.leather.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class OrderDAO {

    public static final String PENDING = "Chờ xác nhận";
    public static final String SHIPPING = "Đang giao";
    public static final String DONE = "Đã giao";
    public static final String CANCELLED = "Đã hủy";

    private Order map(ResultSet rs) throws Exception {
        Order o = new Order();
        o.setId(rs.getInt("id"));
        o.setUserId(rs.getInt("user_id"));
        o.setUsername(rs.getString("username"));
        o.setFullName(rs.getString("full_name"));
        o.setPhone(rs.getString("phone"));
        o.setAddress(rs.getString("address"));
        o.setNote(rs.getString("note"));
        o.setTotal(rs.getDouble("total"));
        o.setDiscount(rs.getDouble("discount"));
        o.setCouponCode(rs.getString("coupon_code"));
        o.setStatus(rs.getString("status"));
        o.setCreatedAt(rs.getTimestamp("created_at"));
        return o;
    }

    public int create(Order o, Collection<CartItem> items) {
        Connection con = null;
        try {
            con = DBContext.getConnection();
            con.setAutoCommit(false);
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO orders (user_id, full_name, phone, address, note, total, discount, coupon_code, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, o.getUserId());
            ps.setString(2, o.getFullName());
            ps.setString(3, o.getPhone());
            ps.setString(4, o.getAddress());
            ps.setString(5, o.getNote());
            ps.setDouble(6, o.getTotal());
            ps.setDouble(7, o.getDiscount());
            boolean hasCoupon = o.getCouponCode() != null && !o.getCouponCode().isEmpty();
            ps.setString(8, hasCoupon ? o.getCouponCode() : null);
            ps.setString(9, PENDING);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            if (hasCoupon) {
                PreparedStatement psCoupon = con.prepareStatement(
                        "UPDATE coupons SET quantity = quantity - 1 WHERE code = ? AND quantity > 0 AND active = 1 AND expired_at >= CURDATE()");
                psCoupon.setString(1, o.getCouponCode());
                if (psCoupon.executeUpdate() == 0) {
                    con.rollback();
                    return 0;
                }
            }

            PreparedStatement psItem = con.prepareStatement(
                    "INSERT INTO order_items (order_id, product_id, product_name, image, price, quantity) VALUES (?, ?, ?, ?, ?, ?)");
            PreparedStatement psStock = con.prepareStatement(
                    "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?");
            for (CartItem item : items) {
                psStock.setInt(1, item.getQuantity());
                psStock.setInt(2, item.getProduct().getId());
                psStock.setInt(3, item.getQuantity());
                if (psStock.executeUpdate() == 0) {
                    con.rollback();
                    return 0;
                }
                psItem.setInt(1, orderId);
                psItem.setInt(2, item.getProduct().getId());
                psItem.setString(3, item.getProduct().getName());
                psItem.setString(4, item.getProduct().getImage());
                psItem.setDouble(5, item.getProduct().getPrice());
                psItem.setInt(6, item.getQuantity());
                psItem.executeUpdate();
            }
            con.commit();
            return orderId;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
            }
        } finally {
            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception ex) {
            }
        }
        return 0;
    }

    public List<Order> getByUser(int userId) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.id WHERE o.user_id = ? ORDER BY o.id DESC";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Order> search(String keyword, String status) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.id WHERE (o.full_name LIKE ? OR o.phone LIKE ? OR u.username LIKE ? OR CAST(o.id AS CHAR) = ?)";
        if (status != null && !status.isEmpty()) {
            sql += " AND o.status = ?";
        }
        sql += " ORDER BY o.id DESC";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String raw = keyword == null ? "" : keyword.trim();
            String k = "%" + raw + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            ps.setString(3, k);
            ps.setString(4, raw);
            if (status != null && !status.isEmpty()) {
                ps.setString(5, status);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getById(int id) {
        String sql = "SELECT o.*, u.username FROM orders o JOIN users u ON o.user_id = u.id WHERE o.id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order o = map(rs);
                o.setItems(getItems(id));
                return o;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<OrderItem> getItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderItem i = new OrderItem();
                i.setId(rs.getInt("id"));
                i.setOrderId(rs.getInt("order_id"));
                i.setProductId(rs.getInt("product_id"));
                i.setProductName(rs.getString("product_name"));
                i.setImage(rs.getString("image"));
                i.setPrice(rs.getDouble("price"));
                i.setQuantity(rs.getInt("quantity"));
                list.add(i);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean cancelByUser(int id, int userId) {
        String sql = "UPDATE orders SET status = ? WHERE id = ? AND user_id = ? AND status = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, CANCELLED);
            ps.setInt(2, id);
            ps.setInt(3, userId);
            ps.setString(4, PENDING);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM orders";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public double revenue() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, DONE);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}
