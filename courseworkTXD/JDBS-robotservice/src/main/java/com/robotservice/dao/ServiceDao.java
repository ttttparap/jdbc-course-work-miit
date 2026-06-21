package com.robotservice.dao;

import com.robotservice.db.ConnectionManager;
import com.robotservice.model.Service;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ServiceDao {

    public List<Service> findAll() throws SQLException {
        String sql = """
                SELECT id_service, id_robot, id_malfunction, id_technician, id_part,
                       failure_reason, total_cost, warranty_end_date 
                FROM detroit.service 
                ORDER BY id_service
                """;
        List<Service> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    public Optional<Service> findById(int id) throws SQLException {
        String sql = """
                SELECT id_service, id_robot, id_malfunction, id_technician, id_part,
                       failure_reason, total_cost, warranty_end_date 
                FROM detroit.service 
                WHERE id_service = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<Service> findByRobotId(int robotId) throws SQLException {
        String sql = """
                SELECT id_service, id_robot, id_malfunction, id_technician, id_part,
                       failure_reason, total_cost, warranty_end_date 
                FROM detroit.service 
                WHERE id_robot = ?
                ORDER BY warranty_end_date DESC
                """;
        List<Service> result = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, robotId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    public int insert(Service service) throws SQLException {
        String sql = """
                INSERT INTO detroit.service (id_robot, id_malfunction, id_technician, id_part,
                                             failure_reason, total_cost, warranty_end_date) 
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, service.getRobotId());
            ps.setInt(2, service.getMalfunctionId());
            ps.setInt(3, service.getTechnicianId());
            ps.setInt(4, service.getPartId());
            ps.setString(5, service.getFailureReason());
            ps.setBigDecimal(6, service.getTotalCost());
            ps.setDate(7, Date.valueOf(service.getWarrantyEndDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    service.setId(id);
                    return id;
                }
            }
            throw new SQLException("Не удалось получить сгенерированный ключ");
        }
    }

    // Создание ремонта в транзакции
    public int createServiceWithTransaction(int robotId, int malfunctionId, int technicianId,
                                            int partId, String failureReason,
                                            BigDecimal totalCost, LocalDate warrantyEndDate) throws SQLException {
        Connection conn = ConnectionManager.getConnection();
        try {
            conn.setAutoCommit(false);

            String sql = """
                    INSERT INTO detroit.service (id_robot, id_malfunction, id_technician, id_part,
                                                 failure_reason, total_cost, warranty_end_date) 
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;
            int serviceId;
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, robotId);
                ps.setInt(2, malfunctionId);
                ps.setInt(3, technicianId);
                ps.setInt(4, partId);
                ps.setString(5, failureReason);
                ps.setBigDecimal(6, totalCost);
                ps.setDate(7, Date.valueOf(warrantyEndDate));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        serviceId = keys.getInt(1);
                    } else {
                        throw new SQLException("Не удалось получить ID");
                    }
                }
            }

            conn.commit();
            return serviceId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public boolean update(Service service) throws SQLException {
        String sql = """
                UPDATE detroit.service 
                SET id_robot = ?, id_malfunction = ?, id_technician = ?, id_part = ?,
                    failure_reason = ?, total_cost = ?, warranty_end_date = ?
                WHERE id_service = ?
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, service.getRobotId());
            ps.setInt(2, service.getMalfunctionId());
            ps.setInt(3, service.getTechnicianId());
            ps.setInt(4, service.getPartId());
            ps.setString(5, service.getFailureReason());
            ps.setBigDecimal(6, service.getTotalCost());
            ps.setDate(7, Date.valueOf(service.getWarrantyEndDate()));
            ps.setInt(8, service.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM detroit.service WHERE id_service = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Service mapRow(ResultSet rs) throws SQLException {
        return new Service(
                rs.getInt("id_service"),
                rs.getInt("id_robot"),
                rs.getInt("id_malfunction"),
                rs.getInt("id_technician"),
                rs.getInt("id_part"),
                rs.getString("failure_reason"),
                rs.getBigDecimal("total_cost"),
                rs.getDate("warranty_end_date").toLocalDate()
        );
    }
}