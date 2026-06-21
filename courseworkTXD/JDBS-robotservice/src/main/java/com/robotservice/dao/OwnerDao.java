package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Owner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OwnerDao {

    public List<Owner> findAll() throws SQLException {
        String sql = """
                SELECT id_owner, passport, last_name, first_name, middle_name 
                FROM detroit.owner 
                ORDER BY id_owner
                """;
        List<Owner> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Owner> findById(int id) throws SQLException {
        String sql = """
                SELECT id_owner, passport, last_name, first_name, middle_name 
                FROM detroit.owner 
                WHERE id_owner = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Owner> findByPassport(String passport) throws SQLException {
        String sql = """
                SELECT id_owner, passport, last_name, first_name, middle_name 
                FROM detroit.owner 
                WHERE passport = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passport);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Owner owner) throws SQLException {
        String sql = """
                INSERT INTO detroit.owner (passport, last_name, first_name, middle_name) 
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, owner.getPassport());
            ps.setString(2, owner.getLastName());
            ps.setString(3, owner.getFirstName());
            ps.setString(4, owner.getMiddleName());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    owner.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Owner owner) throws SQLException {
        String sql = """
                UPDATE detroit.owner 
                SET passport = ?, last_name = ?, first_name = ?, middle_name = ?
                WHERE id_owner = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, owner.getPassport());
            ps.setString(2, owner.getLastName());
            ps.setString(3, owner.getFirstName());
            ps.setString(4, owner.getMiddleName());
            ps.setInt(5, owner.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.owner WHERE id_owner = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Owner mapRow(ResultSet rs) throws SQLException {
        return new Owner(
                rs.getInt("id_owner"),
                rs.getString("passport"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("middle_name")
        );
    }
}