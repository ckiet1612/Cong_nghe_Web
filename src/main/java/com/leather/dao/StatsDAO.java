package com.leather.dao;

import com.leather.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatsDAO {

    public List<Object[]> revenueByMonth(int months) {
        LocalDate first = LocalDate.now().withDayOfMonth(1).minusMonths(months - 1);
        Map<String, double[]> data = new LinkedHashMap<>();
        for (int i = 0; i < months; i++) {
            LocalDate d = first.plusMonths(i);
            data.put(String.format("%02d/%d", d.getMonthValue(), d.getYear()), new double[]{0, 0});
        }
        String sql = "SELECT YEAR(created_at) y, MONTH(created_at) m, "
                + "SUM(CASE WHEN status = ? THEN total ELSE 0 END) revenue, COUNT(*) cnt "
                + "FROM orders WHERE created_at >= ? GROUP BY YEAR(created_at), MONTH(created_at)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, OrderDAO.DONE);
            ps.setDate(2, java.sql.Date.valueOf(first));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String key = String.format("%02d/%d", rs.getInt("m"), rs.getInt("y"));
                double[] v = data.get(key);
                if (v != null) {
                    v[0] = rs.getDouble("revenue");
                    v[1] = rs.getInt("cnt");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        List<Object[]> list = new ArrayList<>();
        for (Map.Entry<String, double[]> e : data.entrySet()) {
            list.add(new Object[]{e.getKey(), e.getValue()[0], (int) e.getValue()[1]});
        }
        return list;
    }

    public Map<String, Integer> countByStatus() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put(OrderDAO.PENDING, 0);
        map.put(OrderDAO.SHIPPING, 0);
        map.put(OrderDAO.DONE, 0);
        map.put(OrderDAO.CANCELLED, 0);
        String sql = "SELECT status, COUNT(*) FROM orders GROUP BY status";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                if (map.containsKey(rs.getString(1))) {
                    map.put(rs.getString(1), rs.getInt(2));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    public List<Object[]> topProducts(int limit) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT oi.product_name, SUM(oi.quantity) qty, SUM(oi.price * oi.quantity) revenue "
                + "FROM order_items oi JOIN orders o ON oi.order_id = o.id "
                + "WHERE o.status <> ? GROUP BY oi.product_name ORDER BY qty DESC, revenue DESC LIMIT ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, OrderDAO.CANCELLED);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3)});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Object[]> revenueByCategory() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT c.name, SUM(oi.price * oi.quantity) revenue "
                + "FROM order_items oi JOIN orders o ON oi.order_id = o.id "
                + "JOIN products p ON oi.product_id = p.id JOIN categories c ON p.category_id = c.id "
                + "WHERE o.status = ? GROUP BY c.name ORDER BY revenue DESC";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, OrderDAO.DONE);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getDouble(2)});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
