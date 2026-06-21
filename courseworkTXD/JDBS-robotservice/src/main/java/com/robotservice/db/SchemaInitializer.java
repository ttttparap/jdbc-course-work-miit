package com.robotservice.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

/**
 * Инициализация схемы БД и заполнение тестовыми данными.
 */
public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Инициализация схемы БД...");
        executeSqlFile("schema.sql");
        seedTestData();
        log.info("Схема БД создана и заполнена тестовыми данными");
    }

    private static void executeSqlFile(String fileName) throws SQLException {
        String sql;
        try (InputStream is = SchemaInitializer.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("SQL-файл не найден: " + fileName);
            sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения SQL-файла: " + fileName, e);
        }

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Выполнен SQL-файл: {}", fileName);
        }
    }

    private static void seedTestData() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                seedOwners(conn);
                seedMalfunctions(conn);
                seedTechnicians(conn);
                seedParts(conn);
                seedRobots(conn);
                seedServices(conn);
                conn.commit();
                log.info("Тестовые данные загружены");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void seedOwners(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.owner (passport, last_name, first_name, middle_name) VALUES (?, ?, ?, ?)";
        Object[][] data = {
                {"4510234567", "Иванов", "Сергей", "Петрович"},
                {"4520345678", "Петрова", "Анна", "Владимировна"},
                {"4530456789", "Сидоров", "Дмитрий", "Алексеевич"},
                {"4540567890", "Козлова", "Екатерина", "Дмитриевна"},
                {"4550678901", "Морозов", "Андрей", "Игоревич"},
                {"4560789012", "Васильева", "Марина", "Александровна"},
                {"4570890123", "Павлов", "Владимир", "Николаевич"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setString(4, (String) row[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedMalfunctions(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.malfunction (description, type) VALUES (?, ?)";
        Object[][] data = {
                {"Отказ двигателя", "Механическая"},
                {"Сбой программного обеспечения", "Программная"},
                {"Разряд батареи", "Электрическая"},
                {"Неисправность датчика", "Электронная"},
                {"Перегрев процессора", "Аппаратная"},
                {"Проблема с соединением Wi-Fi", "Сетевая"},
                {"Механическое повреждение корпуса", "Механическая"},
                {"Сбой системы навигации", "Программная"},
                {"Отказ блока питания", "Электрическая"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedTechnicians(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.technician (specialization, last_name, first_name, middle_name) VALUES (?, ?, ?, ?)";
        Object[][] data = {
                {"Мехатроника", "Смирнов", "Михаил", "Александрович"},
                {"Программист", "Волкова", "Ольга", "Сергеевна"},
                {"Электрик", "Кузнецов", "Павел", "Иванович"},
                {"Аппаратчик", "Новикова", "Татьяна", "Андреевна"},
                {"Сетевой инженер", "Попов", "Алексей", "Дмитриевич"},
                {"Механик", "Соколов", "Игорь", "Владимирович"},
                {"Схемотехник", "Михайлова", "Елена", "Петровна"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setString(4, (String) row[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedParts(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.part (name, price, quantity) VALUES (?, ?, ?)";
        Object[][] data = {
                {"Двигатель постоянного тока", BigDecimal.valueOf(12500.00), 15},
                {"Аккумуляторная батарея 5000mAh", BigDecimal.valueOf(3500.00), 30},
                {"Микроконтроллер STM32", BigDecimal.valueOf(1800.00), 25},
                {"Ультразвуковой датчик", BigDecimal.valueOf(1200.00), 40},
                {"Шестерня металлическая", BigDecimal.valueOf(450.00), 100},
                {"Проводной шлейф 10-pin", BigDecimal.valueOf(250.00), 200},
                {"Wi-Fi модуль ESP8266", BigDecimal.valueOf(800.00), 50},
                {"Радиатор охлаждения", BigDecimal.valueOf(650.00), 35},
                {"Плата управления", BigDecimal.valueOf(4500.00), 12},
                {"Камера глубины", BigDecimal.valueOf(8900.00), 8},
                {"Лазерный дальномер", BigDecimal.valueOf(3400.00), 20},
                {"Резиновые гусеницы", BigDecimal.valueOf(2100.00), 25}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setString(1, (String) row[0]);
                ps.setBigDecimal(2, (BigDecimal) row[1]);
                ps.setInt(3, (Integer) row[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedRobots(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.robot (id_owner, model, serial_number, firmware_version, manufacturer) VALUES (?, ?, ?, ?, ?)";
        Object[][] data = {
                {1, "CyberDog Pro", "CDP-001-2024-0001", "v2.1.3", "Xiaomi"},
                {2, "Roomba i7", "RMB-7X2-2024-0012", "v3.5.0", "iRobot"},
                {1, "Tesla Bot", "TSB-0423-2024-0045", "v1.8.2", "Tesla"},
                {3, "Pepper", "PPR-2024-0089", "v5.2.1", "SoftBank"},
                {4, "Spot", "SPT-0007-2024-0007", "v4.1.0", "Boston Dynamics"},
                {2, "AlphaDog", "ALD-0023-2024-0034", "v1.2.0", "Unitree"},
                {5, "Promobot", "PMB-0091-2024-0123", "v3.0.5", "Promobot"},
                {6, "Vector 2.0", "VCT-2024-0852", "v1.1.9", "Digital Dream Labs"},
                {7, "Cozmo", "COZ-2024-0937", "v2.0.4", "Anki"},
                {3, "Robonaut R2", "RBN-2024-0015", "v3.2.0", "NASA"},
                {4, "Atlas", "ATL-2024-0003", "v4.0.1", "Boston Dynamics"}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setInt(1, (Integer) row[0]);
                ps.setString(2, (String) row[1]);
                ps.setString(3, (String) row[2]);
                ps.setString(4, (String) row[3]);
                ps.setString(5, (String) row[4]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedServices(Connection conn) throws SQLException {
        String sql = "INSERT INTO detroit.service (id_robot, id_malfunction, id_technician, id_part, failure_reason, total_cost, warranty_end_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Object[][] data = {
                {1, 1, 1, 1, "Двигатель издает скрежет при движении", BigDecimal.valueOf(12500.00), LocalDate.of(2027, 4, 15)},
                {2, 3, 3, 2, "Робот перестал заряжаться после 2 часов работы", BigDecimal.valueOf(3500.00), LocalDate.of(2026, 10, 20)},
                {3, 2, 2, 3, "Зависает при выполнении команд навигации", BigDecimal.valueOf(5400.00), LocalDate.of(2026, 12, 1)},
                {1, 4, 4, 4, "Не видит препятствия перед собой", BigDecimal.valueOf(1200.00), LocalDate.of(2026, 8, 30)},
                {4, 6, 5, 7, "Не подключается к домашней сети Wi-Fi", BigDecimal.valueOf(1600.00), LocalDate.of(2026, 11, 10)},
                {5, 1, 1, 1, "Полный отказ двигателей после падения", BigDecimal.valueOf(25000.00), LocalDate.of(2027, 1, 20)},
                {6, 5, 4, 8, "Перегрев при длительной работе", BigDecimal.valueOf(1300.00), LocalDate.of(2026, 9, 5)},
                {7, 2, 2, 3, "Слетела прошивка после обновления", BigDecimal.valueOf(3600.00), LocalDate.of(2026, 12, 15)},
                {3, 3, 3, 2, "Батарея держит заряд менее часа", BigDecimal.valueOf(3500.00), LocalDate.of(2026, 10, 25)},
                {8, 6, 5, 7, "Потеря связи с приложением", BigDecimal.valueOf(800.00), LocalDate.of(2026, 11, 1)},
                {9, 8, 2, 3, "Робот не реагирует на голосовые команды", BigDecimal.valueOf(2500.00), LocalDate.of(2026, 9, 20)},
                {10, 4, 4, 4, "Отказ инфракрасных датчиков", BigDecimal.valueOf(3400.00), LocalDate.of(2027, 2, 10)},
                {11, 1, 6, 1, "Отказ гидравлической системы", BigDecimal.valueOf(18500.00), LocalDate.of(2027, 3, 5)},
                {4, 7, 6, 5, "Трещина на корпусе после падения", BigDecimal.valueOf(4200.00), LocalDate.of(2026, 8, 15)},
                {2, 9, 3, 2, "Не включается после зарядки", BigDecimal.valueOf(2300.00), LocalDate.of(2026, 12, 10)}
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] row : data) {
                ps.setInt(1, (Integer) row[0]);
                ps.setInt(2, (Integer) row[1]);
                ps.setInt(3, (Integer) row[2]);
                ps.setInt(4, (Integer) row[3]);
                ps.setString(5, (String) row[4]);
                ps.setBigDecimal(6, (BigDecimal) row[5]);
                ps.setDate(7, Date.valueOf((LocalDate) row[6]));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}