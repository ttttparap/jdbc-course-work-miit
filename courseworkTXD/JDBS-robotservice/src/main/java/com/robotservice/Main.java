package com.robotservice;

import com.robotservice.db.ConnectionManager;
import com.robotservice.db.SchemaInitializer;
import com.robotservice.service.BusinessQueryService;
import com.robotservice.service.CrudDemoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final CrudDemoService crudDemo = new CrudDemoService();
    private static final BusinessQueryService bizQuery = new BusinessQueryService();

    public static void main(String[] args) {
        System.out.println("=== JDBC Robot Service Demo (Java 21 · PostgreSQL 17 · HikariCP) ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("БД готова.\n");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.print("""
                    [1] CRUD  [2] Запросы  [3] Всё  [0] Выход
                    > """);
        while (running) {
            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu(scanner);
                    case "2" -> runBusinessMenu(scanner);
                    case "3" -> runAllDemo();
                    case "0" -> running = false;
                    default  -> System.out.println("Неверный выбор.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка SQL: " + e.getMessage());
            }
        }

        System.out.println("До свидания!");
        ConnectionManager.close();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────
    private static void runCrudMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Create  [2] Read  [3] Update  [4] Delete
                    [5] Batch   [6] Транзакция  [7] Всё  [0] Назад
                    [8] Задание 1 - обновление прошивки робота
                    [9] Задание 2 - поиск владельца по паспорту
                    [10] Задание 3 - массовая вставка запчастей
                    [11] Задание 4 - средний чек по типу неисправности
                    [12] Задание 5 - создание ремонта в транзакции
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoCreate();
                case "2" -> crudDemo.demoRead();
                case "3" -> crudDemo.demoUpdate();
                case "4" -> crudDemo.demoDelete();
                case "5" -> crudDemo.demoBatchInsert();
                case "6" -> crudDemo.demoTransaction();
                case "7" -> runAllCrud();
                case "8" -> bizQuery.updateFirmware();
                case "9" -> {
                    System.out.print("Паспорт владельца [4510234567]: ");
                    String v = scanner.nextLine().trim();
                    bizQuery.findOwnerByPassport(v.isEmpty() ? "4510234567" : v);
                }
                case "10" -> crudDemo.demoBatchInsert();
                case "11" -> bizQuery.averageBillByMalfunctionType();
                case "12" -> crudDemo.demoTransaction();
                case "0" -> { return; }
                default  -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllCrud() throws SQLException {
        crudDemo.demoCreate();
        crudDemo.demoRead();
        crudDemo.demoUpdate();
        crudDemo.demoDelete();
        crudDemo.demoBatchInsert();
        crudDemo.demoTransaction();
    }

    // ── Бизнес-запросы ────────────────────────────────────────────────────────
    private static void runBusinessMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Все роботы           [2] Ремонты дороже 5000
                    [3] Топ-3 дорогих ремонтов  [4] Статистика по техникам
                    [5] Частые неисправности    [6] Популярные запчасти
                    [7] Полная инфа по ремонту  [8] Средний чек по типу неисправности
                    [9] Запчасти с НДС          [10] ФИО техников
                    [11] Всё                   [0] Назад
                    > """);

            switch (scanner.nextLine().trim()) {
                case "1"  -> bizQuery.allRobots();
                case "2"  -> bizQuery.expensiveServices();
                case "3"  -> bizQuery.top3ExpensiveServices();
                case "4"  -> bizQuery.technicianStats();
                case "5"  -> bizQuery.frequentMalfunctions();
                case "6"  -> bizQuery.popularParts();
                case "7"  -> bizQuery.fullServiceInfo();
                case "8"  -> bizQuery.averageBillByMalfunctionType();
                case "9"  -> bizQuery.partsWithVAT();
                case "10" -> bizQuery.techniciansFullName();
                case "11" -> runAllBusinessQueries();
                case "0"  -> { return; }
                default   -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllBusinessQueries() throws SQLException {
        bizQuery.allRobots();
        bizQuery.expensiveServices();
        bizQuery.top3ExpensiveServices();
        bizQuery.technicianStats();
        bizQuery.frequentMalfunctions();
        bizQuery.popularParts();
        bizQuery.fullServiceInfo();
        bizQuery.averageBillByMalfunctionType();
        bizQuery.partsWithVAT();
        bizQuery.techniciansFullName();
    }

    // ── Запустить всё ─────────────────────────────────────────────────────────
    private static void runAllDemo() throws SQLException {
        System.out.println("\n--- CRUD ---");
        runAllCrud();
        System.out.println("\n--- Бизнес-запросы ---");
        runAllBusinessQueries();
        System.out.println("\nГотово.");
    }
}