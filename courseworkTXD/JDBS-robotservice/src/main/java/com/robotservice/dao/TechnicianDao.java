package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Technician;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TechnicianDao {

    public List<Technician> findAll() throws SQLException {
        String sql = """
                SELECT id_technician, specialization, last_name, first_name, middle_name 
                FROM detroit.technician 
                ORDER BY id_technician
                """;
        List<Technician> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Technician> findById(int id) throws SQLException {
        String sql = """
                SELECT id_technician, specialization, last_name, first_name, middle_name 
                FROM detroit.technician 
                WHERE id_technician = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Technician> findBySpecialization(String specialization) throws SQLException {
        String sql = """
                SELECT id_technician, specialization, last_name, first_name, middle_name 
                FROM detroit.technician 
                WHERE specialization = ?
                ORDER BY last_name
                """;
        List<Technician> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, specialization);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int insert(Technician technician) throws SQLException {
        String sql = """
                INSERT INTO detroit.technician (specialization, last_name, first_name, middle_name) 
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, technician.getSpecialization());
            ps.setString(2, technician.getLastName());
            ps.setString(3, technician.getFirstName());
            ps.setString(4, technician.getMiddleName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    technician.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Technician technician) throws SQLException {
        String sql = """
                UPDATE detroit.technician 
                SET specialization = ?, last_name = ?, first_name = ?, middle_name = ?
                WHERE id_technician = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, technician.getSpecialization());
            ps.setString(2, technician.getLastName());
            ps.setString(3, technician.getFirstName());
            ps.setString(4, technician.getMiddleName());
            ps.setInt(5, technician.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.technician WHERE id_technician = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Technician mapRow(ResultSet rs) throws SQLException {
        return new Technician(
                rs.getInt("id_technician"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("middle_name"),
                rs.getString("specialization")
        );
    }
}