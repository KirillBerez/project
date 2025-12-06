package com.metallurg.gui;

import com.metallurg.database.DatabaseConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class DatabaseFrame extends JFrame {

    private JTable steelBatchesTable;
    private JTable calculationsTable;

    public DatabaseFrame() {
        setupUI();
        loadData();
    }

    private void setupUI() {
        setTitle("База данных - Плавки и расчеты");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Панель заголовка
        JPanel titlePanel = new JPanel();
        JLabel title = new JLabel("БАЗА ДАННЫХ КАЛЬКУЛЯТОРА МЕТАЛЛУРГА");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.BLUE);
        titlePanel.add(title);

        // Панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();

        // Вкладка 1: Стальные плавки
        tabbedPane.addTab("Стальные плавки", createSteelBatchesPanel());

        // Вкладка 2: Расчеты раскисления
        tabbedPane.addTab("Расчеты раскисления", createCalculationsPanel());

        // Панель кнопок
        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("Обновить");
        JButton exportBtn = new JButton("Экспорт");
        JButton closeBtn = new JButton("Закрыть");

        refreshBtn.addActionListener(e -> loadData());
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);
        buttonPanel.add(closeBtn);

        // Добавление компонентов
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JScrollPane createSteelBatchesPanel() {
        String[] columns = {"ID", "Номер плавки", "Дата", "Масса (т)", "Марка стали",
                "Темп. (°C)", "C (%)", "Mn (%)", "O (%)"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        steelBatchesTable = new JTable(model);
        steelBatchesTable.setAutoCreateRowSorter(true);

        return new JScrollPane(steelBatchesTable);
    }

    private JScrollPane createCalculationsPanel() {
        String[] columns = {"ID", "Дата расчета", "Масса (т)", "O начальный (%)",
                "O целевой (%)", "Раскислитель", "Эффективность (%)",
                "Раскислитель (кг)", "ΔT (°C)"};

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        calculationsTable = new JTable(model);
        calculationsTable.setAutoCreateRowSorter(true);

        return new JScrollPane(calculationsTable);
    }

    private void loadData() {
        loadSteelBatches();
        loadCalculations();

        JOptionPane.showMessageDialog(this,
                "Данные загружены из базы данных!",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadSteelBatches() {
        DefaultTableModel model = (DefaultTableModel) steelBatchesTable.getModel();
        model.setRowCount(0);

        String sql = "SELECT id, batch_number, date, weight, steel_grade, " +
                "temperature, carbon, manganese, oxygen " +
                "FROM steel_batches ORDER BY date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("batch_number"),
                        rs.getString("date"),
                        String.format("%.1f", rs.getDouble("weight")),
                        rs.getString("steel_grade"),
                        rs.getDouble("temperature") > 0 ?
                                String.format("%.0f", rs.getDouble("temperature")) : "",
                        String.format("%.3f", rs.getDouble("carbon")),
                        String.format("%.3f", rs.getDouble("manganese")),
                        String.format("%.3f", rs.getDouble("oxygen"))
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки плавок: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCalculations() {
        DefaultTableModel model = (DefaultTableModel) calculationsTable.getModel();
        model.setRowCount(0);

        String sql = "SELECT id, calculation_date, steel_weight, initial_oxygen, " +
                "target_oxygen, deoxidizer_type, efficiency, " +
                "deoxidizer_amount, temperature_change " +
                "FROM deoxidation_calculations ORDER BY calculation_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("calculation_date"),
                        String.format("%.1f", rs.getDouble("steel_weight")),
                        String.format("%.3f", rs.getDouble("initial_oxygen")),
                        String.format("%.3f", rs.getDouble("target_oxygen")),
                        rs.getString("deoxidizer_type"),
                        String.format("%.0f", rs.getDouble("efficiency")),
                        String.format("%.1f", rs.getDouble("deoxidizer_amount")),
                        String.format("%.1f", rs.getDouble("temperature_change"))
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки расчетов: " + e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}