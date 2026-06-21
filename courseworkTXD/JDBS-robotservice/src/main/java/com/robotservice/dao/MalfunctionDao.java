package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Malfunction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы detroit.malfunction.
 */
public class MalfunctionDao {

    public List<Malfunction> findAll() throws SQLException {
        String sql = """
                SELECT id_malfunction, description, type 
                FROM detroit.malfunction 
                ORDER BY id_malfunction
                """;
        List<Malfunction> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Malfunction> findById(int id) throws SQLException {
        String sql = """
                SELECT id_malfunction, description, type 
                FROM detroit.malfunction 
                WHERE id_malfunction = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // Поиск неисправностей по типу
    public List<Malfunction> findByType(String type) throws SQLException {
        String sql = """
                SELECT id_malfunction, description, type 
                FROM detroit.malfunction 
                WHERE type = ?
                ORDER BY description
                """;
        List<Malfunction> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int insert(Malfunction malfunction) throws SQLException {
        String sql = """
                INSERT INTO detroit.malfunction (description, type) 
                VALUES (?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, malfunction.getDescription());
            ps.setString(2, malfunction.getType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    malfunction.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Malfunction malfunction) throws SQLException {
        String sql = """
                UPDATE detroit.malfunction 
                SET description = ?, type = ?
                WHERE id_malfunction = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, malfunction.getDescription());
            ps.setString(2, malfunction.getType());
            ps.setInt(3, malfunction.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.malfunction WHERE id_malfunction = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Malfunction mapRow(ResultSet rs) throws SQLException {
        return new Malfunction(
                rs.getInt("id_malfunction"),
                rs.getString("description"),
                rs.getString("type")
        );
    }
}