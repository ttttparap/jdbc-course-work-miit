package com.robotservice.service;

import com.robotservice.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CrudDemoService {

    private final EntityManagerFactory emf;

    public CrudDemoService() {
        this.emf = Persistence.createEntityManagerFactory("robotservice-pu");
    }

    // ==================== CREATE ====================

    public void demoCreate() {
        System.out.println("=== CREATE — Создание записей ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            // Уникальный паспорт (добавляем timestamp)
            String uniquePassport = "45001112233" + System.currentTimeMillis() % 1000;
            Owner owner = new Owner(uniquePassport, "Тестов", "Тест", "Тестович");
            em.persist(owner);
            System.out.printf("Создан владелец: id=%d, %s%n", owner.getId(), owner.getLastName());

            // Уникальный серийный номер
            String uniqueSerial = "TST-001-2026-" + System.currentTimeMillis() % 1000;
            Robot robot = new Robot(owner, "TestBot", uniqueSerial, "v1.0.0", "TestCorp");
            em.persist(robot);
            System.out.printf("Создан робот: id=%d, %s%n", robot.getId(), robot.getModel());

            Technician tech = new Technician("Тестовая", "Тестер", "Иван", "Иванович");
            em.persist(tech);
            System.out.printf("Создан техник: id=%d, %s%n", tech.getId(), tech.getLastName());

            Malfunction mal = new Malfunction("Тестовая неисправность", "Тестовая");
            em.persist(mal);
            System.out.printf("Создана неисправность: id=%d, %s%n", mal.getId(), mal.getDescription());

            Part part = new Part("Тестовая запчасть", BigDecimal.valueOf(1000.00), 10);
            em.persist(part);
            System.out.printf("Создана запчасть: id=%d, %s%n", part.getId(), part.getName());

            Service service = new Service(robot, mal, tech, part,
                    "Тестовая причина", BigDecimal.valueOf(1500.00), LocalDate.now().plusMonths(6));
            em.persist(service);
            System.out.printf("Создан ремонт: id=%d%n", service.getId());

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== READ ====================

    public void demoRead() {
        System.out.println("=== READ — Чтение данных ===");

        EntityManager em = emf.createEntityManager();
        try {
            System.out.println("\nВсе владельцы:");
            System.out.printf("%-5s %-15s %-20s %-20s%n", "ID", "Паспорт", "Фамилия", "Имя");
            TypedQuery<Owner> ownerQuery = em.createQuery("SELECT o FROM Owner o ORDER BY o.id", Owner.class);
            for (Owner o : ownerQuery.getResultList()) {
                System.out.printf("%-5d %-15s %-20s %-20s%n",
                        o.getId(), o.getPassport(), o.getLastName(), o.getFirstName());
            }

            System.out.println("\nВсе роботы:");
            System.out.printf("%-5s %-10s %-25s %-20s %-15s%n", "ID", "Owner", "Model", "Serial", "Manufacturer");
            TypedQuery<Robot> robotQuery = em.createQuery("SELECT r FROM Robot r ORDER BY r.id", Robot.class);
            for (Robot r : robotQuery.getResultList()) {
                System.out.printf("%-5d %-10d %-25s %-20s %-15s%n",
                        r.getId(), r.getOwner().getId(), r.getModel(), r.getSerialNumber(), r.getManufacturer());
            }

            System.out.println("\nВсе неисправности:");
            System.out.printf("%-5s %-40s %-20s%n", "ID", "Описание", "Тип");
            TypedQuery<Malfunction> malQuery = em.createQuery("SELECT m FROM Malfunction m ORDER BY m.id", Malfunction.class);
            for (Malfunction m : malQuery.getResultList()) {
                System.out.printf("%-5d %-40s %-20s%n",
                        m.getId(), truncate(m.getDescription(), 39), m.getType());
            }

            System.out.println("\nВсе техники:");
            System.out.printf("%-5s %-20s %-20s %-15s%n", "ID", "Фамилия", "Специализация", "Имя");
            TypedQuery<Technician> techQuery = em.createQuery("SELECT t FROM Technician t ORDER BY t.id", Technician.class);
            for (Technician t : techQuery.getResultList()) {
                System.out.printf("%-5d %-20s %-20s %-15s%n",
                        t.getId(), t.getLastName(), t.getSpecialization(), t.getFirstName());
            }

            System.out.println("\nВсе запчасти:");
            System.out.printf("%-5s %-30s %-12s %-10s%n", "ID", "Название", "Цена", "Кол-во");
            TypedQuery<Part> partQuery = em.createQuery("SELECT p FROM Part p ORDER BY p.id", Part.class);
            for (Part p : partQuery.getResultList()) {
                System.out.printf("%-5d %-30s %-12.2f %-10d%n",
                        p.getId(), truncate(p.getName(), 29), p.getPrice(), p.getQuantity());
            }

            System.out.println("\nВсе ремонты:");
            System.out.printf("%-5s %-10s %-10s %-12s %-15s %-12s%n",
                    "ID", "Robot", "Malfunc", "Technician", "Cost", "Warranty");
            TypedQuery<Service> serviceQuery = em.createQuery("SELECT s FROM Service s ORDER BY s.id", Service.class);
            for (Service s : serviceQuery.getResultList()) {
                System.out.printf("%-5d %-10d %-10d %-12d %-15.2f %-12s%n",
                        s.getId(), s.getRobot().getId(), s.getMalfunction().getId(),
                        s.getTechnician().getId(), s.getTotalCost(), s.getWarrantyEndDate());
            }

        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== UPDATE ====================

    public void demoUpdate() {
        System.out.println("=== UPDATE — Обновление данных ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Owner owner = em.find(Owner.class, 1);
            if (owner != null) {
                String oldLastName = owner.getLastName();
                owner.setLastName("Обновлён");
                em.merge(owner);
                System.out.printf("Обновлён владелец id=1: '%s' → '%s'%n", oldLastName, owner.getLastName());
                owner.setLastName(oldLastName);
                em.merge(owner);
            }

            Robot robot = em.find(Robot.class, 1);
            if (robot != null) {
                String oldFirmware = robot.getFirmwareVersion();
                robot.setFirmwareVersion("v9.9.9");
                em.merge(robot);
                System.out.printf("Обновлён робот id=1: firmware '%s' → '%s'%n", oldFirmware, robot.getFirmwareVersion());
                robot.setFirmwareVersion(oldFirmware);
                em.merge(robot);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== DELETE ====================

    public void demoDelete() {
        System.out.println("=== DELETE — Удаление данных ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Owner temp = new Owner("9999999999", "Удали", "Меня", "Тест");
            em.persist(temp);
            em.flush();
            int tempId = temp.getId();
            System.out.printf("Создан временный владелец id=%d%n", tempId);

            temp = em.find(Owner.class, tempId);
            if (temp != null) {
                em.remove(temp);
                System.out.printf("Удалён владелец id=%d (успех=true)%n", tempId);
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Удаление несуществующего id=99999 (успех=false)");
        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== BATCH INSERT ====================

    public void demoBatchInsert() {
        System.out.println("=== BATCH INSERT — Массовая вставка запчастей ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            for (int i = 1; i <= 5; i++) {
                Part part = new Part("Batch-запчасть " + i, BigDecimal.valueOf(i * 100), i * 10);
                em.persist(part);
            }

            em.getTransaction().commit();
            System.out.println("Вставлено 5 запчастей (batch)");

            em.getTransaction().begin();
            TypedQuery<Part> query = em.createQuery(
                    "SELECT p FROM Part p WHERE p.name LIKE 'Batch-%'", Part.class);
            for (Part p : query.getResultList()) {
                em.remove(p);
            }
            em.getTransaction().commit();
            System.out.println("Тестовые запчасти удалены");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Ошибка: " + e.getMessage());
        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== TRANSACTION ====================

    public void demoTransaction() {
        System.out.println("=== TRANSACTION — Создание ремонта с проверкой ===");

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Owner owner = new Owner("1111111111", "Транзакция", "Тест", "Тестович");
            em.persist(owner);

            Robot robot = new Robot(owner, "TransBot", "TRN-001", "v1.0", "TestCorp");
            em.persist(robot);
            em.flush();

            Malfunction mal = em.find(Malfunction.class, 1);
            Technician tech = em.find(Technician.class, 1);
            Part part = em.find(Part.class, 1);

            if (mal != null && tech != null && part != null) {
                Service service = new Service(robot, mal, tech, part,
                        "Тестовая транзакция", BigDecimal.valueOf(5000),
                        LocalDate.now().plusMonths(3));
                em.persist(service);
                System.out.printf("Ремонт создан в транзакции: id=%d%n", service.getId());

                em.remove(service);
                em.remove(robot);
                em.remove(owner);
                System.out.println("Тестовые данные удалены");
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.printf("Ошибка транзакции: %s%n", e.getMessage());
        } finally {
            em.close();
        }

        System.out.println();
    }

    // ==================== CLOSE ====================

    public void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    // ==================== UTILS ====================

    private static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "..." : s;
    }
}