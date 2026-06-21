package com.robotservice.util;

import com.robotservice.entity.*;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Заполнение БД тестовыми данными.
 */
public class DataSeeder {

    public static void seedData() {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            em.getTransaction().begin();

            // Проверяем, есть ли уже данные
            long count = em.createQuery("SELECT COUNT(o) FROM Owner o", Long.class)
                    .getSingleResult();
            if (count > 0) {
                System.out.println("Данные уже существуют, пропускаем seed");
                em.getTransaction().rollback();
                return;
            }

            // Владельцы
            Owner owner1 = new Owner("4510234567", "Иванов", "Сергей", "Петрович");
            Owner owner2 = new Owner("4520345678", "Петрова", "Анна", "Владимировна");
            Owner owner3 = new Owner("4530456789", "Сидоров", "Дмитрий", "Алексеевич");
            em.persist(owner1);
            em.persist(owner2);
            em.persist(owner3);

            // Роботы
            Robot robot1 = new Robot(owner1, "CyberDog Pro", "CDP-001-2024-0001", "v2.1.3", "Xiaomi");
            Robot robot2 = new Robot(owner2, "Roomba i7", "RMB-7X2-2024-0012", "v3.5.0", "iRobot");
            Robot robot3 = new Robot(owner1, "Tesla Bot", "TSB-0423-2024-0045", "v1.8.2", "Tesla");
            em.persist(robot1);
            em.persist(robot2);
            em.persist(robot3);

            // Неисправности
            Malfunction mal1 = new Malfunction("Отказ двигателя", "Механическая");
            Malfunction mal2 = new Malfunction("Сбой программного обеспечения", "Программная");
            Malfunction mal3 = new Malfunction("Разряд батареи", "Электрическая");
            em.persist(mal1);
            em.persist(mal2);
            em.persist(mal3);

            // Техники
            Technician tech1 = new Technician("Мехатроника", "Смирнов", "Михаил", "Александрович");
            Technician tech2 = new Technician("Программист", "Волкова", "Ольга", "Сергеевна");
            Technician tech3 = new Technician("Электрик", "Кузнецов", "Павел", "Иванович");
            em.persist(tech1);
            em.persist(tech2);
            em.persist(tech3);

            // Запчасти
            Part part1 = new Part("Двигатель постоянного тока", BigDecimal.valueOf(12500.00), 15);
            Part part2 = new Part("Аккумуляторная батарея 5000mAh", BigDecimal.valueOf(3500.00), 30);
            Part part3 = new Part("Микроконтроллер STM32", BigDecimal.valueOf(1800.00), 25);
            em.persist(part1);
            em.persist(part2);
            em.persist(part3);

            // Ремонты
            Service service1 = new Service(robot1, mal1, tech1, part1,
                    "Двигатель издает скрежет при движении", BigDecimal.valueOf(12500.00),
                    LocalDate.of(2027, 4, 15));
            Service service2 = new Service(robot2, mal3, tech3, part2,
                    "Робот перестал заряжаться после 2 часов работы", BigDecimal.valueOf(3500.00),
                    LocalDate.of(2026, 10, 20));
            Service service3 = new Service(robot3, mal2, tech2, part3,
                    "Зависает при выполнении команд навигации", BigDecimal.valueOf(5400.00),
                    LocalDate.of(2026, 12, 1));
            em.persist(service1);
            em.persist(service2);
            em.persist(service3);

            em.getTransaction().commit();
            System.out.println("Тестовые данные загружены успешно!");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.out.println("Ошибка при загрузке данных: " + e.getMessage());
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}