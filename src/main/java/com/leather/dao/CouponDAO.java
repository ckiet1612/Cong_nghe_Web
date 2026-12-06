package com.leather.dao;

import com.leather.model.Coupon;
import com.leather.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CouponDAO {

    private Coupon map(ResultSet rs) throws Exception {
        Coupon c = new Coupon();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setDiscountPercent(rs.getInt("discount_percent"));
        c.setMaxDiscount(rs.getDouble("max_discount"));
        c.setMinOrder(rs.getDouble("min_order"));
        c.setQuantity(rs.getInt("quantity"));
        c.setExpiredAt(rs.getDate("expired_at"));
        c.setActive(rs.getBoolean("active"));
        return c;
    }

    public List<Coupon> getAll(String keyword) {
        List<Coupon> list = new ArrayList<>();
        String sql = "SELECT * FROM coupons WHERE code LIKE ? ORDER BY id DESC";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String k = keyword == null ? "" : keyword.trim();
            ps.setString(1, "%" + k + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Coupon getById(int id) {
        String sql = "SELECT * FROM coupons WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public Coupon getByCode(String code) {
        if (code == null) {
            return null;
        }
        String sql = "SELECT * FROM coupons WHERE code = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Coupon c) {
        String sql = "INSERT INTO coupons (code, discount_percent, max_discount, min_order, quantity, expired_at, active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setInt(2, c.getDiscountPercent());
            ps.setDouble(3, c.getMaxDiscount());
            ps.setDouble(4, c.getMinOrder());
            ps.setInt(5, c.getQuantity());
            ps.setDate(6, c.getExpiredAt());
            ps.setBoolean(7, c.isActive());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Coupon c) {
        String sql = "UPDATE coupons SET code = ?, discount_percent = ?, max_discount = ?, min_order = ?, quantity = ?, expired_at = ?, active = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setInt(2, c.getDiscountPercent());
            ps.setDouble(3, c.getMaxDiscount());
            ps.setDouble(4, c.getMinOrder());
            ps.setInt(5, c.getQuantity());
            ps.setDate(6, c.getExpiredAt());
            ps.setBoolean(7, c.isActive());
            ps.setInt(8, c.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM coupons WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean toggleActive(int id) {
        String sql = "UPDATE coupons SET active = NOT active WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existsCode(String code, int excludeId) {
        String sql = "SELECT COUNT(*) FROM coupons WHERE code = ? AND id <> ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, code.trim().toUpperCase());
            ps.setInt(2, excludeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}
