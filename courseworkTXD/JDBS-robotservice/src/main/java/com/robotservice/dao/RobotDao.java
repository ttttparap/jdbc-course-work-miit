package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Robot;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для таблицы detroit.robot.
 */
public class RobotDao {

    public List<Robot> findAll() throws SQLException {
        String sql = """
                SELECT id_robot, id_owner, model, serial_number, firmware_version, manufacturer 
                FROM detroit.robot 
                ORDER BY id_robot
                """;
        List<Robot> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Robot> findById(int id) throws SQLException {
        String sql = """
                SELECT id_robot, id_owner, model, serial_number, firmware_version, manufacturer 
                FROM detroit.robot 
                WHERE id_robot = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    // Поиск роботов по владельцу
    public List<Robot> findByOwnerId(int ownerId) throws SQLException {
        String sql = """
                SELECT id_robot, id_owner, model, serial_number, firmware_version, manufacturer 
                FROM detroit.robot 
                WHERE id_owner = ?
                ORDER BY model
                """;
        List<Robot> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ownerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    // Поиск по серийному номеру
    public Optional<Robot> findBySerialNumber(String serialNumber) throws SQLException {
        String sql = """
                SELECT id_robot, id_owner, model, serial_number, firmware_version, manufacturer 
                FROM detroit.robot 
                WHERE serial_number = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serialNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public int insert(Robot robot) throws SQLException {
        String sql = """
                INSERT INTO detroit.robot (id_owner, model, serial_number, firmware_version, manufacturer) 
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, robot.getOwnerId());
            ps.setString(2, robot.getModel());
            ps.setString(3, robot.getSerialNumber());
            ps.setString(4, robot.getFirmwareVersion());
            ps.setString(5, robot.getManufacturer());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    robot.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    public boolean update(Robot robot) throws SQLException {
        String sql = """
                UPDATE detroit.robot 
                SET id_owner = ?, model = ?, serial_number = ?, firmware_version = ?, manufacturer = ?
                WHERE id_robot = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, robot.getOwnerId());
            ps.setString(2, robot.getModel());
            ps.setString(3, robot.getSerialNumber());
            ps.setString(4, robot.getFirmwareVersion());
            ps.setString(5, robot.getManufacturer());
            ps.setInt(6, robot.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.robot WHERE id_robot = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Robot mapRow(ResultSet rs) throws SQLException {
        return new Robot(
                rs.getInt("id_robot"),
                rs.getInt("id_owner"),
                rs.getString("model"),
                rs.getString("serial_number"),
                rs.getString("firmware_version"),
                rs.getString("manufacturer")
        );
    }
}