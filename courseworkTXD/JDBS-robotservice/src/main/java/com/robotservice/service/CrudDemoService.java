package com.robotservice.service;

import com.robotservice.dao.*;
import com.robotservice.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CrudDemoService {

    private final OwnerDao ownerDao = new OwnerDao();
    private final RobotDao robotDao = new RobotDao();
    private final MalfunctionDao malfunctionDao = new MalfunctionDao();
    private final TechnicianDao technicianDao = new TechnicianDao();
    private final PartDao partDao = new PartDao();
    private final ServiceDao serviceDao = new ServiceDao();

    // ==================== CREATE ====================

    public void demoCreate() throws SQLException {
        System.out.println("=== CREATE — Создание записей ===");

        Owner owner = new Owner("45001112233", "Тестов", "Тест", "Тестович");
        int ownerId = ownerDao.insert(owner);
        System.out.printf("Создан владелец: id=%d, %s%n", ownerId, owner.getLastName());

        Robot robot = new Robot(ownerId, "TestBot", "TST-001-2026", "v1.0.0", "TestCorp");
        int robotId = robotDao.insert(robot);
        System.out.printf("Создан робот: id=%d, %s%n", robotId, robot.getModel());

        Technician tech = new Technician("Тестер", "Иван", "Иванович", "Тестовая");
        int techId = technicianDao.insert(tech);
        System.out.printf("Создан техник: id=%d, %s%n", techId, tech.getLastName());

        Malfunction mal = new Malfunction("Тестовая неисправность", "Тестовая");
        int malId = malfunctionDao.insert(mal);
        System.out.printf("Создана неисправность: id=%d, %s%n", malId, mal.getDescription());

        Part part = new Part("Тестовая запчасть", BigDecimal.valueOf(1000.00), 10);
        int partId = partDao.insert(part);
        System.out.printf("Создана запчасть: id=%d, %s%n", partId, part.getName());

        Service service = new Service(robotId, malId, techId, partId,
                "Тестовая причина", BigDecimal.valueOf(1500.00), LocalDate.now().plusMonths(6));
        int serviceId = serviceDao.insert(service);
        System.out.printf("Создан ремонт: id=%d%n", serviceId);

        System.out.println();
    }

    // ==================== READ ====================

    public void demoRead() throws SQLException {
        System.out.println("=== READ — Чтение данных ===");

        System.out.println("\nВсе владельцы:");
        System.out.printf("%-5s %-15s %-20s %-20s%n", "ID", "Паспорт", "Фамилия", "Имя");
        for (Owner o : ownerDao.findAll()) {
            System.out.printf("%-5d %-15s %-20s %-20s%n",
                    o.getId(), o.getPassport(), o.getLastName(), o.getFirstName());
        }

        System.out.println("\nВсе роботы:");
        System.out.printf("%-5s %-10s %-25s %-20s %-15s%n", "ID", "Owner", "Model", "Serial", "Manufacturer");
        for (Robot r : robotDao.findAll()) {
            System.out.printf("%-5d %-10d %-25s %-20s %-15s%n",
                    r.getId(), r.getOwnerId(), r.getModel(), r.getSerialNumber(), r.getManufacturer());
        }

        System.out.println("\nВсе неисправности:");
        System.out.printf("%-5s %-40s %-20s%n", "ID", "Описание", "Тип");
        for (Malfunction m : malfunctionDao.findAll()) {
            System.out.printf("%-5d %-40s %-20s%n",
                    m.getId(), truncate(m.getDescription(), 39), m.getType());
        }

        System.out.println("\nВсе техники:");
        System.out.printf("%-5s %-20s %-20s %-15s%n", "ID", "Фамилия", "Специализация", "Имя");
        for (Technician t : technicianDao.findAll()) {
            System.out.printf("%-5d %-20s %-20s %-15s%n",
                    t.getId(), t.getLastName(), t.getSpecialization(), t.getFirstName());
        }

        System.out.println("\nВсе запчасти:");
        System.out.printf("%-5s %-30s %-12s %-10s%n", "ID", "Название", "Цена", "Кол-во");
        for (Part p : partDao.findAll()) {
            System.out.printf("%-5d %-30s %-12.2f %-10d%n",
                    p.getId(), truncate(p.getName(), 29), p.getPrice(), p.getQuantity());
        }

        System.out.println("\nВсе ремонты:");
        System.out.printf("%-5s %-10s %-10s %-12s %-15s %-12s%n",
                "ID", "Robot", "Malfunc", "Technician", "Cost", "Warranty");
        for (Service s : serviceDao.findAll()) {
            System.out.printf("%-5d %-10d %-10d %-12d %-15.2f %-12s%n",
                    s.getId(), s.getRobotId(), s.getMalfunctionId(),
                    s.getTechnicianId(), s.getTotalCost(), s.getWarrantyEndDate());
        }

        System.out.println();
    }

    // ==================== UPDATE ====================

    public void demoUpdate() throws SQLException {
        System.out.println("=== UPDATE — Обновление данных ===");

        // Обновление владельца
        ownerDao.findById(1).ifPresent(o -> {
            String oldLastName = o.getLastName();
            o.setLastName("Обновлён");
            try {
                boolean ok = ownerDao.update(o);
                System.out.printf("Обновлён владелец id=1: '%s' → '%s' (успех=%b)%n",
                        oldLastName, o.getLastName(), ok);
                o.setLastName(oldLastName);
                ownerDao.update(o);
            } catch (SQLException e) {
                System.out.println("Ошибка обновления: " + e.getMessage());
            }
        });

        // Обновление робота (прошивка)
        robotDao.findById(1).ifPresent(r -> {
            String oldFirmware = r.getFirmwareVersion();
            r.setFirmwareVersion("v9.9.9");
            try {
                boolean ok = robotDao.update(r);
                System.out.printf("Обновлён робот id=1: firmware '%s' → '%s' (успех=%b)%n",
                        oldFirmware, r.getFirmwareVersion(), ok);
                r.setFirmwareVersion(oldFirmware);
                robotDao.update(r);
            } catch (SQLException e) {
                System.out.println("Ошибка обновления: " + e.getMessage());
            }
        });

        System.out.println();
    }

    // ==================== DELETE ====================

    public void demoDelete() throws SQLException {
        System.out.println("=== DELETE — Удаление данных ===");

        Owner temp = new Owner("9999999999", "Удали", "Меня", "Тест");
        int tempId = ownerDao.insert(temp);
        System.out.printf("Создан временный владелец id=%d%n", tempId);

        boolean deleted = ownerDao.delete(tempId);
        System.out.printf("Удалён владелец id=%d (успех=%b)%n", tempId, deleted);

        boolean notFound = ownerDao.delete(99999);
        System.out.printf("Удаление несуществующего id=99999 (успех=%b)%n", notFound);

        System.out.println();
    }

    // ==================== BATCH INSERT ====================

    public void demoBatchInsert() throws SQLException {
        System.out.println("=== BATCH INSERT — Массовая вставка запчастей ===");

        List<Part> parts = List.of(
                new Part("Batch-запчасть 1", BigDecimal.valueOf(100), 10),
                new Part("Batch-запчасть 2", BigDecimal.valueOf(200), 20),
                new Part("Batch-запчасть 3", BigDecimal.valueOf(300), 30),
                new Part("Batch-запчасть 4", BigDecimal.valueOf(400), 40),
                new Part("Batch-запчасть 5", BigDecimal.valueOf(500), 50)
        );

        long start = System.nanoTime();
        int count = partDao.batchInsert(parts);
        long elapsed = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("Вставлено %d запчастей за %d мс (batch)%n", count, elapsed);

        // Удалим тестовые
        for (Part p : parts) {
            if (p.getId() > 0) partDao.delete(p.getId());
        }
        System.out.println("Тестовые запчасти удалены");

        System.out.println();
    }

    // ==================== TRANSACTION ====================

    public void demoTransaction() throws SQLException {
        System.out.println("=== TRANSACTION — Создание ремонта с проверкой ===");

        try {
            // Создаём нового владельца и робота для теста
            Owner owner = new Owner("1111111111", "Транзакция", "Тест", "Тестович");
            int ownerId = ownerDao.insert(owner);

            Robot robot = new Robot(ownerId, "TransBot", "TRN-001", "v1.0", "TestCorp");
            int robotId = robotDao.insert(robot);

            // Создаём ремонт в транзакции
            int serviceId = serviceDao.createServiceWithTransaction(
                    robotId, 1, 1, 1, "Тестовая транзакция", BigDecimal.valueOf(5000),
                    LocalDate.now().plusMonths(3));
            System.out.printf("Ремонт создан в транзакции: id=%d%n", serviceId);

            // Откатим — удалим всё
            serviceDao.delete(serviceId);
            robotDao.delete(robotId);
            ownerDao.delete(ownerId);
            System.out.println("Тестовые данные удалены");

        } catch (SQLException e) {
            System.out.printf("Ошибка транзакции: %s%n", e.getMessage());
        }

        System.out.println();
    }

    // ==================== УТИЛИТЫ ====================

    public static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}