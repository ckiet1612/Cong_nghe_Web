package com.leather.dao;

import com.leather.model.Review;
import com.leather.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    private static final String SELECT = "SELECT r.id, r.product_id, r.user_id, r.rating, r.comment, r.created_at, "
            + "u.username, u.full_name, p.name AS product_name, p.image AS product_image "
            + "FROM reviews r JOIN users u ON r.user_id = u.id JOIN products p ON r.product_id = p.id ";

    private Review map(ResultSet rs) throws Exception {
        Review r = new Review();
        r.setId(rs.getInt("id"));
        r.setProductId(rs.getInt("product_id"));
        r.setProductName(rs.getString("product_name"));
        r.setProductImage(rs.getString("product_image"));
        r.setUserId(rs.getInt("user_id"));
        r.setUsername(rs.getString("username"));
        r.setFullName(rs.getString("full_name"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        return r;
    }

    public List<Review> getByProduct(int productId) {
        List<Review> list = new ArrayList<>();
        String sql = SELECT + "WHERE r.product_id = ? ORDER BY r.created_at DESC, r.id DESC";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public int[] getRatingCounts(int productId) {
        int[] counts = new int[6];
        String sql = "SELECT rating, COUNT(*) AS total FROM reviews WHERE product_id = ? GROUP BY rating";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int star = rs.getInt("rating");
                if (star >= 1 && star <= 5) {
                    counts[star] = rs.getInt("total");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return counts;
    }

    public Review findByUserAndProduct(int userId, int productId) {
        String sql = SELECT + "WHERE r.user_id = ? AND r.product_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return map(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean hasPurchased(int userId, int productId) {
        String sql = "SELECT 1 FROM orders o JOIN order_items i ON i.order_id = o.id "
                + "WHERE o.user_id = ? AND i.product_id = ? AND o.status = ? LIMIT 1";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setString(3, OrderDAO.DONE);
            return ps.executeQuery().next();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean save(Review r) {
        String sql = "INSERT INTO reviews (product_id, user_id, rating, comment) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE rating = VALUES(rating), comment = VALUES(comment), created_at = NOW()";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, r.getProductId());
            ps.setInt(2, r.getUserId());
            ps.setInt(3, r.getRating());
            ps.setString(4, r.getComment());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteByUser(int id, int userId) {
        String sql = "DELETE FROM reviews WHERE id = ? AND user_id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reviews WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Review> search(String keyword, int rating) {
        List<Review> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        if (hasKeyword) {
            sql.append("AND (p.name LIKE ? OR u.username LIKE ? OR u.full_name LIKE ? OR r.comment LIKE ?) ");
        }
        if (rating >= 1 && rating <= 5) {
            sql.append("AND r.rating = ? ");
        }
        sql.append("ORDER BY r.created_at DESC, r.id DESC");
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int index = 1;
            if (hasKeyword) {
                String like = "%" + keyword.trim() + "%";
                for (int i = 0; i < 4; i++) {
                    ps.setString(index++, like);
                }
            }
            if (rating >= 1 && rating <= 5) {
                ps.setInt(index++, rating);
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

    public int count() {
        String sql = "SELECT COUNT(*) FROM reviews";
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
}
