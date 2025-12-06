package com.metallurg.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:metallurg_calculator.db";
    private static Connection connection = null;

    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DB_URL);
                System.out.println("База данных подключена: metallurg_calculator.db");
                initializeDatabase();
            } catch (SQLException e) {
                System.err.println("Ошибка подключения к БД: " + e.getMessage());
            }
        }
        return connection;
    }

    private static void initializeDatabase() {
        String[] createTables = {
                // Таблица стальных плавок
                "CREATE TABLE IF NOT EXISTS steel_batches (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "batch_number TEXT UNIQUE NOT NULL," +
                        "date TEXT NOT NULL," +
                        "weight REAL NOT NULL," +
                        "steel_grade TEXT NOT NULL," +
                        "temperature REAL," +
                        "carbon REAL," +
                        "silicon REAL," +
                        "manganese REAL," +
                        "phosphorus REAL," +
                        "sulfur REAL," +
                        "oxygen REAL," +
                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                        ")",

                // Таблица расчетов раскисления
                "CREATE TABLE IF NOT EXISTS deoxidation_calculations (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "calculation_date TEXT NOT NULL," +
                        "steel_weight REAL NOT NULL," +
                        "initial_oxygen REAL NOT NULL," +
                        "target_oxygen REAL NOT NULL," +
                        "deoxidizer_type TEXT NOT NULL," +
                        "efficiency REAL NOT NULL," +
                        "oxygen_to_remove REAL NOT NULL," +
                        "deoxidizer_amount REAL NOT NULL," +
                        "temperature_change REAL," +
                        "cost REAL," +
                        "notes TEXT" +
                        ")",

                // Таблица расчетов МНЛЗ
                "CREATE TABLE IF NOT EXISTS ccm_calculations (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "calculation_date TEXT NOT NULL," +
                        "machine_type TEXT NOT NULL," +
                        "billet_width REAL NOT NULL," +
                        "billet_thickness REAL NOT NULL," +
                        "casting_speed REAL NOT NULL," +
                        "superheat REAL NOT NULL," +
                        "water_intensity REAL NOT NULL," +
                        "productivity REAL," +
                        "metallurgical_length REAL," +
                        "total_water_flow REAL," +
                        "heat_flow REAL," +
                        "notes TEXT" +
                        ")"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : createTables) {
                stmt.execute(sql);
            }
            System.out.println("Таблицы базы данных созданы");

            // Добавляем тестовые данные
            insertSampleData();

        } catch (SQLException e) {
            System.err.println("Ошибка инициализации БД: " + e.getMessage());
        }
    }

    private static void insertSampleData() {
        try (Statement stmt = connection.createStatement()) {
            // Проверяем, есть ли уже данные
            var rs = stmt.executeQuery("SELECT COUNT(*) as count FROM steel_batches");
            if (rs.next() && rs.getInt("count") == 0) {
                // Добавляем тестовые плавки
                String[] inserts = {
                        "INSERT INTO steel_batches (batch_number, date, weight, steel_grade, " +
                                "temperature, carbon, silicon, manganese, phosphorus, sulfur, oxygen) " +
                                "VALUES ('BATCH-2024-001', '2024-01-15', 150.5, 'Ст3', 1550, " +
                                "0.18, 0.25, 0.65, 0.025, 0.020, 0.045)",

                        "INSERT INTO steel_batches (batch_number, date, weight, steel_grade, " +
                                "temperature, carbon, silicon, manganese, phosphorus, sulfur, oxygen) " +
                                "VALUES ('BATCH-2024-002', '2024-01-16', 120.0, '09Г2С', 1560, " +
                                "0.09, 0.85, 1.45, 0.020, 0.015, 0.035)",

                        "INSERT INTO steel_batches (batch_number, date, weight, steel_grade, " +
                                "temperature, carbon, silicon, manganese, phosphorus, sulfur, oxygen) " +
                                "VALUES ('BATCH-2024-003', '2024-01-17', 180.0, 'Ст5', 1545, " +
                                "0.28, 0.20, 0.55, 0.030, 0.025, 0.050)"
                };

                for (String sql : inserts) {
                    stmt.execute(sql);
                }
                System.out.println("Добавлены тестовые данные в БД");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка добавления тестовых данных: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Подключение к БД закрыто");
            } catch (SQLException e) {
                System.err.println("Ошибка закрытия соединения: " + e.getMessage());
            }
        }
    }
}