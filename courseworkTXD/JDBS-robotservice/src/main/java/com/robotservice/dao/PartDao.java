package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Part;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PartDao {

    public List<Part> findAll() throws SQLException {
        String sql = """
                SELECT id_part, name, price, quantity 
                FROM detroit.part 
                ORDER BY id_part
                """;
        List<Part> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Part> findById(int id) throws SQLException {
        String sql = """
                SELECT id_part, name, price, quantity 
                FROM detroit.part 
                WHERE id_part = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Part> findByPriceRange(BigDecimal min, BigDecimal max) throws SQLException {
        String sql = """
                SELECT id_part, name, price, quantity 
                FROM detroit.part 
                WHERE price BETWEEN ? AND ?
                ORDER BY price
                """;
        List<Part> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, min);
            ps.setBigDecimal(2, max);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int insert(Part part) throws SQLException {
        String sql = """
                INSERT INTO detroit.part (name, price, quantity) 
                VALUES (?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, part.getName());
            ps.setBigDecimal(2, part.getPrice());
            ps.setInt(3, part.getQuantity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    part.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    // Batch-вставка для массовой вставки запчастей
    public int batchInsert(List<Part> parts) throws SQLException {
        String sql = "INSERT INTO detroit.part (name, price, quantity) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (Part p : parts) {
                ps.setString(1, p.getName());
                ps.setBigDecimal(2, p.getPrice());
                ps.setInt(3, p.getQuantity());
                ps.addBatch();
            }
            int[] results = ps.executeBatch();

            // Получаем сгенерированные ID
            try (ResultSet keys = ps.getGeneratedKeys()) {
                for (Part p : parts) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }
            return results.length;
        }
    }

    public boolean update(Part part) throws SQLException {
        String sql = """
                UPDATE detroit.part 
                SET name = ?, price = ?, quantity = ?
                WHERE id_part = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, part.getName());
            ps.setBigDecimal(2, part.getPrice());
            ps.setInt(3, part.getQuantity());
            ps.setInt(4, part.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.part WHERE id_part = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Part mapRow(ResultSet rs) throws SQLException {
        return new Part(
                rs.getInt("id_part"),
                rs.getString("name"),
                rs.getBigDecimal("price"),
                rs.getInt("quantity")
        );
    }
}