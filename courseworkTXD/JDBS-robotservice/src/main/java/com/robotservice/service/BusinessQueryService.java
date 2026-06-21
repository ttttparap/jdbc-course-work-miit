package com.robotservice.service;

import com.robotservice.db.ConnectionManager;

import java.sql.*;

public class BusinessQueryService {

    // ===== ЗАДАНИЕ 1: Обновление прошивки робота =====
    public void updateFirmware() throws SQLException {
        System.out.println("=== Задание 1: Обновление прошивки робота ===");
        String sql = "UPDATE detroit.robot SET firmware_version = 'v2.3.0' " +
                "WHERE id_robot = 1 RETURNING id_robot, model, firmware_version";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                System.out.printf("Обновлён робот: id=%d, модель=%s, прошивка=%s%n",
                        rs.getInt("id_robot"), rs.getString("model"), rs.getString("firmware_version"));
            }
        }
        System.out.println();
    }

    // ===== ЗАДАНИЕ 2: Поиск владельца по паспорту =====
    public void findOwnerByPassport(String passport) throws SQLException {
        System.out.println("=== Задание 2: Поиск владельца по паспорту " + passport + " ===");
        String sql = "SELECT id_owner, passport, " +
                "CONCAT_WS(' ', last_name, first_name, middle_name) AS fio " +
                "FROM detroit.owner WHERE passport = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passport);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.printf("Найден: id=%d, паспорт=%s, ФИО=%s%n",
                            rs.getInt("id_owner"), rs.getString("passport"), rs.getString("fio"));
                } else {
                    System.out.println("Владелец не найден");
                }
            }
        }
        System.out.println();
    }

    // ===== ЗАДАНИЕ 4: Средний чек по типу неисправности =====
    public void averageBillByMalfunctionType() throws SQLException {
        System.out.println("=== Задание 4: Средний чек по типу неисправности ===");
        String sql = "SELECT m.type AS \"Тип неисправности\", " +
                "COUNT(s.id_service) AS \"Количество ремонтов\", " +
                "ROUND(AVG(s.total_cost), 2) AS \"Средний чек\" " +
                "FROM detroit.malfunction m " +
                "JOIN detroit.service s ON m.id_malfunction = s.id_malfunction " +
                "GROUP BY m.type ORDER BY \"Средний чек\" DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-25s %-15s %-15s%n", "Тип", "Ремонтов", "Средний чек");
            while (rs.next()) {
                System.out.printf("%-25s %-15d %-15.2f%n",
                        rs.getString("Тип неисправности"),
                        rs.getInt("Количество ремонтов"),
                        rs.getBigDecimal("Средний чек"));
            }
        }
        System.out.println();
    }

    // ===== 1. Все роботы =====
    public void allRobots() throws SQLException {
        System.out.println("=== Все роботы ===");
        String sql = "SELECT id_robot, id_owner, model, serial_number, firmware_version, manufacturer " +
                "FROM detroit.robot ORDER BY id_robot";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-8s %-20s %-25s %-10s %-15s%n",
                    "ID", "Owner", "Model", "Serial", "FW", "Manufacturer");
            while (rs.next()) {
                System.out.printf("%-5d %-8d %-20s %-25s %-10s %-15s%n",
                        rs.getInt("id_robot"),
                        rs.getInt("id_owner"),
                        truncate(rs.getString("model"), 19),
                        truncate(rs.getString("serial_number"), 24),
                        rs.getString("firmware_version"),
                        rs.getString("manufacturer"));
            }
        }
        System.out.println();
    }

    // ===== 2. Ремонты дороже 5000 =====
    public void expensiveServices() throws SQLException {
        System.out.println("=== Ремонты дороже 5000 ===");
        String sql = "SELECT id_service, total_cost, failure_reason " +
                "FROM detroit.service WHERE total_cost > 5000 ORDER BY total_cost DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-12s %-50s%n", "ID", "Стоимость", "Причина");
            while (rs.next()) {
                System.out.printf("%-5d %-12.2f %-50s%n",
                        rs.getInt("id_service"),
                        rs.getBigDecimal("total_cost"),
                        truncate(rs.getString("failure_reason"), 49));
            }
        }
        System.out.println();
    }

    // ===== 3. Топ-3 дорогих ремонтов =====
    public void top3ExpensiveServices() throws SQLException {
        System.out.println("=== Топ-3 самых дорогих ремонтов ===");
        String sql = "SELECT id_service, total_cost, failure_reason " +
                "FROM detroit.service ORDER BY total_cost DESC LIMIT 3";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-5s %-12s %-50s%n", "#", "ID", "Стоимость", "Причина");
            int rank = 1;
            while (rs.next()) {
                System.out.printf("%-5s %-5d %-12.2f %-50s%n",
                        "#" + rank,
                        rs.getInt("id_service"),
                        rs.getBigDecimal("total_cost"),
                        truncate(rs.getString("failure_reason"), 49));
                rank++;
            }
        }
        System.out.println();
    }

    // ===== 4. Статистика по техникам =====
    public void technicianStats() throws SQLException {
        System.out.println("=== Статистика по техникам ===");
        String sql = "SELECT " +
                "CONCAT_WS(' ', t.last_name, t.first_name) AS \"Техник\", " +
                "t.specialization AS \"Специализация\", " +
                "COUNT(s.id_service) AS \"Количество ремонтов\", " +
                "COALESCE(SUM(s.total_cost), 0) AS \"Общая стоимость\" " +
                "FROM detroit.technician t " +
                "LEFT JOIN detroit.service s ON t.id_technician = s.id_technician " +
                "GROUP BY t.id_technician, t.last_name, t.first_name, t.specialization " +
                "ORDER BY \"Общая стоимость\" DESC NULLS LAST";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-25s %-20s %-12s %-15s%n", "Техник", "Специализация", "Ремонтов", "Стоимость");
            while (rs.next()) {
                System.out.printf("%-25s %-20s %-12d %-15.2f%n",
                        truncate(rs.getString("Техник"), 24),
                        truncate(rs.getString("Специализация"), 19),
                        rs.getInt("Количество ремонтов"),
                        rs.getBigDecimal("Общая стоимость"));
            }
        }
        System.out.println();
    }

    // ===== 5. Частые неисправности =====
    public void frequentMalfunctions() throws SQLException {
        System.out.println("=== Самые частые неисправности ===");
        String sql = "SELECT m.description AS \"Неисправность\", " +
                "COUNT(s.id_service) AS \"Частота\" " +
                "FROM detroit.malfunction m " +
                "JOIN detroit.service s ON m.id_malfunction = s.id_malfunction " +
                "GROUP BY m.id_malfunction, m.description " +
                "ORDER BY \"Частота\" DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-45s %-10s%n", "Неисправность", "Частота");
            while (rs.next()) {
                System.out.printf("%-45s %-10d%n",
                        truncate(rs.getString("Неисправность"), 44),
                        rs.getInt("Частота"));
            }
        }
        System.out.println();
    }

    // ===== 6. Популярные запчасти =====
    public void popularParts() throws SQLException {
        System.out.println("=== Самые используемые запчасти ===");
        String sql = "SELECT p.name AS \"Запчасть\", " +
                "COUNT(s.id_service) AS \"Использований\" " +
                "FROM detroit.part p " +
                "JOIN detroit.service s ON p.id_part = s.id_part " +
                "GROUP BY p.id_part, p.name " +
                "ORDER BY \"Использований\" DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-35s %-15s%n", "Запчасть", "Использований");
            while (rs.next()) {
                System.out.printf("%-35s %-15d%n",
                        truncate(rs.getString("Запчасть"), 34),
                        rs.getInt("Использований"));
            }
        }
        System.out.println();
    }

    // ===== 7. Полная инфа по ремонту =====
    public void fullServiceInfo() throws SQLException {
        System.out.println("=== Полная информация по ремонтам ===");
        String sql = "SELECT " +
                "s.id_service AS \"Номер ремонта\", " +
                "r.model AS \"Модель\", " +
                "r.serial_number AS \"Серийный номер\", " +
                "m.description AS \"Неисправность\", " +
                "m.type AS \"Тип неисправности\", " +
                "p.name AS \"Запчасть\", " +
                "p.price AS \"Цена запчасти\", " +
                "CONCAT_WS(' ', t.last_name, t.first_name) AS \"Техник\", " +
                "s.total_cost AS \"Стоимость\", " +
                "s.warranty_end_date AS \"Гарантия до\" " +
                "FROM detroit.service s " +
                "JOIN detroit.robot r ON s.id_robot = r.id_robot " +
                "JOIN detroit.malfunction m ON s.id_malfunction = m.id_malfunction " +
                "JOIN detroit.technician t ON s.id_technician = t.id_technician " +
                "JOIN detroit.part p ON s.id_part = p.id_part " +
                "ORDER BY s.total_cost DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-15s %-18s %-25s %-15s %-12s %-12s%n",
                    "№", "Модель", "Серийный", "Неисправность", "Техник", "Стоимость", "Гарантия");
            while (rs.next()) {
                System.out.printf("%-5d %-15s %-18s %-25s %-15s %-12.2f %-12s%n",
                        rs.getInt("Номер ремонта"),
                        truncate(rs.getString("Модель"), 14),
                        truncate(rs.getString("Серийный номер"), 17),
                        truncate(rs.getString("Неисправность"), 24),
                        truncate(rs.getString("Техник"), 14),
                        rs.getBigDecimal("Стоимость"),
                        rs.getDate("Гарантия до"));
            }
        }
        System.out.println();
    }

    // ===== 9. Запчасти с НДС =====
    public void partsWithVAT() throws SQLException {
        System.out.println("=== Запчасти с НДС 20% ===");
        String sql = "SELECT name AS \"Запчасть\", " +
                "price AS \"Цена без НДС\", " +
                "price * 0.20 AS \"НДС\", " +
                "price * 1.20 AS \"Цена с НДС\" " +
                "FROM detroit.part ORDER BY price DESC";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-35s %-15s %-10s %-15s%n", "Запчасть", "Без НДС", "НДС", "С НДС");
            while (rs.next()) {
                System.out.printf("%-35s %-15.2f %-10.2f %-15.2f%n",
                        truncate(rs.getString("Запчасть"), 34),
                        rs.getBigDecimal("Цена без НДС"),
                        rs.getBigDecimal("НДС"),
                        rs.getBigDecimal("Цена с НДС"));
            }
        }
        System.out.println();
    }

    // ===== 10. ФИО техников =====
    public void techniciansFullName() throws SQLException {
        System.out.println("=== ФИО техников ===");
        String sql = "SELECT " +
                "CONCAT_WS(' ', last_name, first_name, middle_name) AS \"ФИО техника\", " +
                "specialization AS \"Специализация\" " +
                "FROM detroit.technician ORDER BY last_name";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-35s %-20s%n", "ФИО техника", "Специализация");
            while (rs.next()) {
                System.out.printf("%-35s %-20s%n",
                        truncate(rs.getString("ФИО техника"), 34),
                        rs.getString("Специализация"));
            }
        }
        System.out.println();
    }

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "..." : s;
    }
}