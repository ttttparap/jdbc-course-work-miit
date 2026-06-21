package com.robotservice.service;

import com.robotservice.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.util.List;

public class BusinessQueryService {

    private final EntityManagerFactory emf;

    public BusinessQueryService() {
        this.emf = Persistence.createEntityManagerFactory("robotservice-pu");
    }

    // ===== 1. Все роботы (HQL) =====
    public void allRobots() {
        System.out.println("=== Все роботы ===");
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Robot> query = em.createQuery(
                    "SELECT r FROM Robot r ORDER BY r.id", Robot.class);
            List<Robot> robots = query.getResultList();

            System.out.printf("%-5s %-10s %-20s %-25s %-10s %-15s%n",
                    "ID", "Owner", "Model", "Serial", "FW", "Manufacturer");
            for (Robot r : robots) {
                System.out.printf("%-5d %-10d %-20s %-25s %-10s %-15s%n",
                        r.getId(),
                        r.getOwner() != null ? r.getOwner().getId() : 0,
                        truncate(r.getModel(), 19),
                        truncate(r.getSerialNumber(), 24),
                        r.getFirmwareVersion(),
                        r.getManufacturer());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 2. Ремонты дороже 5000 (HQL) =====
    public void expensiveServices() {
        System.out.println("=== Ремонты дороже 5000 ===");
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Service> query = em.createQuery(
                    "SELECT s FROM Service s WHERE s.totalCost > 5000 ORDER BY s.totalCost DESC",
                    Service.class);
            List<Service> services = query.getResultList();

            System.out.printf("%-5s %-12s %-50s%n", "ID", "Стоимость", "Причина");
            for (Service s : services) {
                System.out.printf("%-5d %-12.2f %-50s%n",
                        s.getId(),
                        s.getTotalCost(),
                        truncate(s.getFailureReason(), 49));
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 3. Топ-3 дорогих ремонтов (HQL) =====
    public void top3ExpensiveServices() {
        System.out.println("=== Топ-3 самых дорогих ремонтов ===");
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Service> query = em.createQuery(
                    "SELECT s FROM Service s ORDER BY s.totalCost DESC", Service.class);
            query.setMaxResults(3);
            List<Service> services = query.getResultList();

            System.out.printf("%-5s %-5s %-12s %-50s%n", "#", "ID", "Стоимость", "Причина");
            int rank = 1;
            for (Service s : services) {
                System.out.printf("%-5s %-5d %-12.2f %-50s%n",
                        "#" + rank,
                        s.getId(),
                        s.getTotalCost(),
                        truncate(s.getFailureReason(), 49));
                rank++;
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 4. Статистика по техникам (Native SQL) =====
    public void technicianStats() {
        System.out.println("=== Статистика по техникам ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT " +
                    "CONCAT_WS(' ', t.last_name, t.first_name) AS tech_name, " +
                    "t.specialization, " +
                    "COUNT(s.id_service) AS repair_count, " +
                    "COALESCE(SUM(s.total_cost), 0) AS total_cost " +
                    "FROM detroit.technician t " +
                    "LEFT JOIN detroit.service s ON t.id_technician = s.id_technician " +
                    "GROUP BY t.id_technician, t.last_name, t.first_name, t.specialization " +
                    "ORDER BY total_cost DESC NULLS LAST";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-25s %-20s %-12s %-15s%n", "Техник", "Специализация", "Ремонтов", "Стоимость");
            for (Object[] row : results) {
                System.out.printf("%-25s %-20s %-12d %-15.2f%n",
                        truncate((String) row[0], 24),
                        truncate((String) row[1], 19),
                        ((Number) row[2]).intValue(),
                        ((Number) row[3]).doubleValue());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 5. Частые неисправности (Native SQL) =====
    public void frequentMalfunctions() {
        System.out.println("=== Самые частые неисправности ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT m.description, COUNT(s.id_service) AS freq " +
                    "FROM detroit.malfunction m " +
                    "JOIN detroit.service s ON m.id_malfunction = s.id_malfunction " +
                    "GROUP BY m.id_malfunction, m.description " +
                    "ORDER BY freq DESC";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-45s %-10s%n", "Неисправность", "Частота");
            for (Object[] row : results) {
                System.out.printf("%-45s %-10d%n",
                        truncate((String) row[0], 44),
                        ((Number) row[1]).intValue());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 6. Популярные запчасти (Native SQL) =====
    public void popularParts() {
        System.out.println("=== Самые используемые запчасти ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT p.name, COUNT(s.id_service) AS usage_count " +
                    "FROM detroit.part p " +
                    "JOIN detroit.service s ON p.id_part = s.id_part " +
                    "GROUP BY p.id_part, p.name " +
                    "ORDER BY usage_count DESC";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-35s %-15s%n", "Запчасть", "Использований");
            for (Object[] row : results) {
                System.out.printf("%-35s %-15d%n",
                        truncate((String) row[0], 34),
                        ((Number) row[1]).intValue());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 7. Полная инфа по ремонту (Native SQL) =====
    public void fullServiceInfo() {
        System.out.println("=== Полная информация по ремонтам ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT " +
                    "s.id_service, r.model, r.serial_number, " +
                    "m.description AS malfunction_desc, m.type, " +
                    "p.name AS part_name, p.price, " +
                    "CONCAT_WS(' ', t.last_name, t.first_name) AS tech_name, " +
                    "s.total_cost, s.warranty_end_date " +
                    "FROM detroit.service s " +
                    "JOIN detroit.robot r ON s.id_robot = r.id_robot " +
                    "JOIN detroit.malfunction m ON s.id_malfunction = m.id_malfunction " +
                    "JOIN detroit.technician t ON s.id_technician = t.id_technician " +
                    "JOIN detroit.part p ON s.id_part = p.id_part " +
                    "ORDER BY s.total_cost DESC";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-5s %-15s %-18s %-25s %-15s %-12s %-12s%n",
                    "№", "Модель", "Серийный", "Неисправность", "Техник", "Стоимость", "Гарантия");
            for (Object[] row : results) {
                System.out.printf("%-5d %-15s %-18s %-25s %-15s %-12.2f %-12s%n",
                        ((Number) row[0]).intValue(),
                        truncate((String) row[1], 14),
                        truncate((String) row[2], 17),
                        truncate((String) row[3], 24),
                        truncate((String) row[7], 14),
                        ((Number) row[8]).doubleValue(),
                        row[9] != null ? row[9].toString() : "-");
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 8. Средний чек по типу неисправности (Native SQL) =====
    public void averageBillByMalfunctionType() {
        System.out.println("=== Средний чек по типу неисправности ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT m.type, COUNT(s.id_service) AS cnt, " +
                    "ROUND(AVG(s.total_cost), 2) AS avg_cost " +
                    "FROM detroit.malfunction m " +
                    "JOIN detroit.service s ON m.id_malfunction = s.id_malfunction " +
                    "GROUP BY m.type " +
                    "ORDER BY avg_cost DESC";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-25s %-15s %-15s%n", "Тип", "Ремонтов", "Средний чек");
            for (Object[] row : results) {
                System.out.printf("%-25s %-15d %-15.2f%n",
                        row[0] != null ? row[0].toString() : "N/A",
                        ((Number) row[1]).intValue(),
                        ((Number) row[2]).doubleValue());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 9. Запчасти с НДС (Native SQL) =====
    public void partsWithVAT() {
        System.out.println("=== Запчасти с НДС 20% ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT name, price, price * 0.20 AS vat, price * 1.20 AS price_with_vat " +
                    "FROM detroit.part ORDER BY price DESC";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-35s %-15s %-10s %-15s%n", "Запчасть", "Без НДС", "НДС", "С НДС");
            for (Object[] row : results) {
                System.out.printf("%-35s %-15.2f %-10.2f %-15.2f%n",
                        truncate((String) row[0], 34),
                        ((Number) row[1]).doubleValue(),
                        ((Number) row[2]).doubleValue(),
                        ((Number) row[3]).doubleValue());
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== 10. ФИО техников (Native SQL) =====
    public void techniciansFullName() {
        System.out.println("=== ФИО техников ===");
        EntityManager em = emf.createEntityManager();
        try {
            String sql = "SELECT CONCAT_WS(' ', last_name, first_name, middle_name) AS fio, " +
                    "specialization FROM detroit.technician ORDER BY last_name";

            var query = em.createNativeQuery(sql);
            List<Object[]> results = query.getResultList();

            System.out.printf("%-35s %-20s%n", "ФИО техника", "Специализация");
            for (Object[] row : results) {
                System.out.printf("%-35s %-20s%n",
                        truncate((String) row[0], 34),
                        row[1] != null ? row[1].toString() : "-");
            }
        } finally {
            em.close();
        }
        System.out.println();
    }

    // ===== CLOSE =====
    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    // ===== UTILS =====
    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "..." : s;
    }
}