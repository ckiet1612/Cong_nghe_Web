package com.leather.dao;

import com.leather.model.Product;
import com.leather.util.DBContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String BASE = "SELECT p.*, c.name AS category_name, "
            + "(SELECT COALESCE(AVG(r.rating), 0) FROM reviews r WHERE r.product_id = p.id) AS avg_rating, "
            + "(SELECT COUNT(*) FROM reviews r WHERE r.product_id = p.id) AS review_count "
            + "FROM products p JOIN categories c ON p.category_id = c.id";

    private Product map(ResultSet rs) throws Exception {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setPrice(rs.getDouble("price"));
        p.setStock(rs.getInt("stock"));
        p.setMaterial(rs.getString("material"));
        p.setColor(rs.getString("color"));
        p.setDescription(rs.getString("description"));
        p.setImage(rs.getString("image"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setAvgRating(rs.getDouble("avg_rating"));
        p.setReviewCount(rs.getInt("review_count"));
        return p;
    }

    public List<Product> getAll() {
        return search(null, 0, null, null, null);
    }

    public List<Product> getLatest(int limit) {
        List<Product> list = new ArrayList<>();
        String sql = BASE + " ORDER BY p.id DESC LIMIT ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Product> getByCategory(int categoryId) {
        return search(null, categoryId, null, null, null);
    }

    public List<Product> getRelated(int categoryId, int excludeId, int limit) {
        List<Product> list = new ArrayList<>();
        String sql = BASE + " WHERE p.category_id = ? AND p.id <> ? ORDER BY RAND() LIMIT ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            ps.setInt(2, excludeId);
            ps.setInt(3, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public Product getById(int id) {
        String sql = BASE + " WHERE p.id = ?";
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

    private String buildWhere(String keyword, int categoryId, Double minPrice, Double maxPrice, List<Object> params) {
        String where = " WHERE 1 = 1";
        if (keyword != null && !keyword.trim().isEmpty()) {
            where += " AND (p.name LIKE ? OR p.material LIKE ? OR p.color LIKE ? OR c.name LIKE ?)";
            String k = "%" + keyword.trim() + "%";
            params.add(k);
            params.add(k);
            params.add(k);
            params.add(k);
        }
        if (categoryId > 0) {
            where += " AND p.category_id = ?";
            params.add(categoryId);
        }
        if (minPrice != null) {
            where += " AND p.price >= ?";
            params.add(minPrice);
        }
        if (maxPrice != null) {
            where += " AND p.price <= ?";
            params.add(maxPrice);
        }
        return where;
    }

    private String buildOrder(String sort) {
        if ("price_asc".equals(sort)) {
            return " ORDER BY p.price ASC, p.id DESC";
        } else if ("price_desc".equals(sort)) {
            return " ORDER BY p.price DESC, p.id DESC";
        } else if ("name".equals(sort)) {
            return " ORDER BY p.name ASC, p.id DESC";
        }
        return " ORDER BY p.id DESC";
    }

    private List<Product> query(String sql, List<Object> params) {
        List<Product> list = new ArrayList<>();
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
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

    public List<Product> search(String keyword, int categoryId, Double minPrice, Double maxPrice, String sort) {
        List<Object> params = new ArrayList<>();
        String sql = BASE + buildWhere(keyword, categoryId, minPrice, maxPrice, params) + buildOrder(sort);
        return query(sql, params);
    }

    public int countSearch(String keyword, int categoryId, Double minPrice, Double maxPrice) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM products p JOIN categories c ON p.category_id = c.id"
                + buildWhere(keyword, categoryId, minPrice, maxPrice, params);
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Product> searchPaged(String keyword, int categoryId, Double minPrice, Double maxPrice,
                                     String sort, int offset, int limit) {
        List<Object> params = new ArrayList<>();
        String sql = BASE + buildWhere(keyword, categoryId, minPrice, maxPrice, params) + buildOrder(sort)
                + " LIMIT ? OFFSET ?";
        params.add(limit);
        params.add(offset);
        return query(sql, params);
    }

    public boolean insert(Product p) {
        String sql = "INSERT INTO products (name, category_id, price, stock, material, color, description, image) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getMaterial());
            ps.setString(6, p.getColor());
            ps.setString(7, p.getDescription());
            ps.setString(8, p.getImage());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Product p) {
        String sql = "UPDATE products SET name = ?, category_id = ?, price = ?, stock = ?, material = ?, color = ?, description = ?, image = ? WHERE id = ?";
        try (Connection con = DBContext.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setString(5, p.getMaterial());
            ps.setString(6, p.getColor());
            ps.setString(7, p.getDescription());
            ps.setString(8, p.getImage());
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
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
        String sql = "SELECT COUNT(*) FROM products";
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
