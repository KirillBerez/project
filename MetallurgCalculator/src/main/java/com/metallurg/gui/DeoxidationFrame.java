package com.metallurg.gui;

import com.metallurg.calculators.DeoxidationCalculator;
import com.metallurg.database.DatabaseConnection;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class DeoxidationFrame extends JFrame {

    private DeoxidationCalculator calculator;

    // Основные поля ввода
    private JTextField weightField;
    private JTextField initialOxygenField;
    private JTextField targetOxygenField;
    private JComboBox<String> deoxidizerCombo;
    private JTextField efficiencyField;

    // Легирующие элементы
    private JTextField carbonField;
    private JTextField manganeseField;
    private JTextField siliconField;
    private JTextField chromiumField;

    // Кнопки
    private JButton calculateButton;
    private JButton clearButton;
    private JButton saveButton;
    private JButton loadButton;

    // Области вывода
    private JTextArea resultArea;
    private JTextArea alloyResultArea;

    public DeoxidationFrame() {
        calculator = new DeoxidationCalculator();
        setupUI();
        loadLastCalculation();
    }

    private void setupUI() {
        setTitle("Расчет раскисления и легирования стали");
        setSize(1000, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Панель заголовка
        JPanel titlePanel = createTitlePanel();

        // Панель с вкладками
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Основные параметры", createMainPanel());
        tabbedPane.addTab("Легирующие элементы", createAlloyPanel());
        tabbedPane.addTab("Результаты", createResultPanel());

        // Панель кнопок
        JPanel buttonPanel = createButtonPanel();

        // Добавление компонентов
        add(titlePanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(220, 240, 255));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("РАСЧЕТ РАСКИСЛЕНИЯ И ЛЕГИРОВАНИЯ СТАЛИ");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(0, 0, 139));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel subtitle = new JLabel("Задача 8: Расчет для агрегата комплексной обработки стали");
        subtitle.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitle.setForeground(Color.DARK_GRAY);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);

        panel.add(title, BorderLayout.CENTER);
        panel.add(subtitle, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMainPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Масса стали
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Масса стали (тонны):"), gbc);

        gbc.gridx = 1;
        weightField = new JTextField(15);
        weightField.setText("150.0");
        panel.add(weightField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("(типично: 100-350 т)"), gbc);

        // Начальный кислород
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Начальный кислород (%):"), gbc);

        gbc.gridx = 1;
        initialOxygenField = new JTextField(15);
        initialOxygenField.setText("0.045");
        panel.add(initialOxygenField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("(типично: 0.03-0.06%)"), gbc);

        // Целевой кислород
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Целевой кислород (%):"), gbc);

        gbc.gridx = 1;
        targetOxygenField = new JTextField(15);
        targetOxygenField.setText("0.003");
        panel.add(targetOxygenField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("(типично: 0.001-0.005%)"), gbc);

        // Раскислитель
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Тип раскислителя:"), gbc);

        gbc.gridx = 1;
        deoxidizerCombo = new JComboBox<>(new String[]{
                "Алюминий (Al)", "Кремний (Si)", "Марганец (Mn)", "Кальций (Ca)"
        });
        panel.add(deoxidizerCombo, gbc);

        // Эффективность
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(new JLabel("Эффективность раскисления (%):"), gbc);

        gbc.gridx = 1;
        efficiencyField = new JTextField(15);
        efficiencyField.setText("85");
        panel.add(efficiencyField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("(Al: 80-95%, Si: 60-75%)"), gbc);

        // Информационная панель
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;

        JTextArea infoArea = new JTextArea(4, 40);
        infoArea.setText("СТЕХИОМЕТРИЧЕСКИЕ КОЭФФИЦИЕНТЫ:\n" +
                "• Al: 0.889 (2Al + 3O = Al₂O₃)\n" +
                "• Si: 0.467 (Si + 2O = SiO₂)\n" +
                "• Mn: 0.348 (Mn + O = MnO)\n" +
                "• Ca: 0.714 (Ca + O = CaO)");
        infoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoArea.setEditable(false);
        infoArea.setBackground(new Color(245, 245, 245));
        infoArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        panel.add(new JScrollPane(infoArea), gbc);

        return panel;
    }

    private JPanel createAlloyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Легирующие элементы (введите целевое содержание в %)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Углерод
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Углерод (C):"), gbc);

        gbc.gridx = 1;
        carbonField = new JTextField(10);
        carbonField.setText("0.18");
        panel.add(carbonField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("% (типично: 0.05-0.40%)"), gbc);

        // Марганец
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Марганец (Mn):"), gbc);

        gbc.gridx = 1;
        manganeseField = new JTextField(10);
        manganeseField.setText("1.20");
        panel.add(manganeseField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("% (типично: 0.30-1.50%)"), gbc);

        // Кремний
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Кремний (Si):"), gbc);

        gbc.gridx = 1;
        siliconField = new JTextField(10);
        siliconField.setText("0.35");
        panel.add(siliconField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("% (типично: 0.15-0.60%)"), gbc);

        // Хром
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Хром (Cr):"), gbc);

        gbc.gridx = 1;
        chromiumField = new JTextField(10);
        chromiumField.setText("0.30");
        panel.add(chromiumField, gbc);

        gbc.gridx = 2;
        panel.add(new JLabel("% (типично: 0.10-1.00%)"), gbc);

        // Кнопка расчета легирования
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 3;
        JButton calcAlloyButton = new JButton("Рассчитать легирующие добавки");
        calcAlloyButton.setBackground(new Color(100, 149, 237));
        calcAlloyButton.setForeground(Color.WHITE);
        calcAlloyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateAlloyAdditions();
            }
        });
        panel.add(calcAlloyButton, gbc);

        // Область для результатов легирования
        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        alloyResultArea = new JTextArea(10, 40);
        alloyResultArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        alloyResultArea.setEditable(false);
        alloyResultArea.setBorder(BorderFactory.createTitledBorder("Результаты расчета легирования"));

        panel.add(new JScrollPane(alloyResultArea), gbc);

        return panel;
    }

    private JPanel createResultPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        resultArea = new JTextArea();
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultArea.setEditable(false);
        resultArea.setBackground(new Color(255, 255, 240));

        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Результаты расчета раскисления"));

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBackground(new Color(240, 240, 240));

        calculateButton = new JButton("Рассчитать раскисление");
        calculateButton.setBackground(new Color(34, 139, 34));
        calculateButton.setForeground(Color.WHITE);
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));
        calculateButton.setPreferredSize(new Dimension(200, 40));
        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateDeoxidation();
            }
        });

        clearButton = new JButton("Очистить");
        clearButton.setBackground(Color.GRAY);
        clearButton.setForeground(Color.WHITE);
        clearButton.setPreferredSize(new Dimension(120, 40));
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });

        saveButton = new JButton("Сохранить в БД");
        saveButton.setBackground(new Color(70, 130, 180));
        saveButton.setForeground(Color.WHITE);
        saveButton.setPreferredSize(new Dimension(150, 40));
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveToDatabase();
            }
        });

        loadButton = new JButton("Загрузить из БД");
        loadButton.setBackground(new Color(138, 43, 226));
        loadButton.setForeground(Color.WHITE);
        loadButton.setPreferredSize(new Dimension(150, 40));
        loadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadFromDatabase();
            }
        });

        panel.add(calculateButton);
        panel.add(clearButton);
        panel.add(saveButton);
        panel.add(loadButton);

        return panel;
    }

    private void calculateDeoxidation() {
        try {
            // Получение параметров
            double weight = Double.parseDouble(weightField.getText());
            double initOxygen = Double.parseDouble(initialOxygenField.getText());
            double targetOxygen = Double.parseDouble(targetOxygenField.getText());
            String deoxidizer = (String) deoxidizerCombo.getSelectedItem();
            String deoxidizerCode = getDeoxidizerCode(deoxidizer);
            double efficiency = Double.parseDouble(efficiencyField.getText());

            // Валидация
            if (weight <= 0) throw new Exception("Масса стали должна быть больше 0");
            if (initOxygen <= targetOxygen)
                throw new Exception("Целевой кислород должен быть меньше начального");
            if (efficiency <= 0 || efficiency > 100)
                throw new Exception("Эффективность должна быть от 0 до 100%");

            // Расчет с использованием калькулятора
            DeoxidationCalculator.CalculationResult result =
                    calculator.calculate(weight, initOxygen, targetOxygen,
                            deoxidizerCode, efficiency);

            // Отображение результатов
            displayResults(result, weight, initOxygen, targetOxygen,
                    deoxidizer, efficiency);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка ввода чисел!\nПроверьте правильность введенных значений.",
                    "Ошибка ввода",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Ошибка расчета",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void calculateAlloyAdditions() {
        try {
            double weight = Double.parseDouble(weightField.getText());

            // Создаем мапы для расчетов
            Map<String, Double> targetComposition = new HashMap<>();
            Map<String, Double> currentComposition = new HashMap<>();
            Map<String, Double> recoveryRates = new HashMap<>();

            // Заполняем целевой состав
            targetComposition.put("C", Double.parseDouble(carbonField.getText()));
            targetComposition.put("Mn", Double.parseDouble(manganeseField.getText()));
            targetComposition.put("Si", Double.parseDouble(siliconField.getText()));
            targetComposition.put("Cr", Double.parseDouble(chromiumField.getText()));

            // Текущий состав (предположим, что стали нет этих элементов)
            currentComposition.put("C", 0.0);
            currentComposition.put("Mn", 0.0);
            currentComposition.put("Si", 0.0);
            currentComposition.put("Cr", 0.0);

            // Выход элементов (типичные значения)
            recoveryRates.put("C", 95.0);  // 95% для углерода
            recoveryRates.put("Mn", 85.0); // 85% для марганца
            recoveryRates.put("Si", 75.0); // 75% для кремния
            recoveryRates.put("Cr", 90.0); // 90% для хрома

            // Расчет добавок
            Map<String, Double> additions = calculator.calculateAlloying(
                    weight, targetComposition, currentComposition, recoveryRates);

            // Отображение результатов
            displayAlloyResults(additions, weight);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка ввода чисел в полях легирования!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayResults(DeoxidationCalculator.CalculationResult result,
                                double weight, double initOxygen, double targetOxygen,
                                String deoxidizer, double efficiency) {

        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║          РЕЗУЛЬТАТЫ РАСЧЕТА РАСКИСЛЕНИЯ СТАЛИ           ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n\n");

        sb.append("ИСХОДНЫЕ ДАННЫЕ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  Масса стали:           %8.1f т\n", weight));
        sb.append(String.format("  Кислород начальный:    %8.3f %%\n", initOxygen));
        sb.append(String.format("  Кислород целевой:      %8.3f %%\n", targetOxygen));
        sb.append(String.format("  Раскислитель:          %8s\n", deoxidizer));
        sb.append(String.format("  Эффективность:         %8.0f %%\n\n", efficiency));

        sb.append("РАСЧЕТНЫЕ РЕЗУЛЬТАТЫ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");
        sb.append(String.format("  Кислород для удаления: %8.1f кг\n", result.getOxygenToRemove()));
        sb.append(String.format("  Количество раскислителя:%7.1f кг\n", result.getDeoxidizerAmount()));
        sb.append(String.format("  Изменение температуры: %8.1f °C\n", result.getTemperatureChange()));
        sb.append(String.format("  Ориентировочная стоимость:%5.0f руб\n\n", result.getCost()));

        sb.append("РЕКОМЕНДАЦИИ:\n");
        sb.append("────────────────────────────────────────────────────────────\n");
        sb.append("  1. Вносить раскислитель порциями (2-3 добавки)\n");
        sb.append("  2. Контролировать температуру после каждой добавки\n");
        sb.append("  3. Перемешивать ванну для равномерного распределения\n");
        sb.append("  4. Проверять конечный кислород после раскисления\n");

        resultArea.setText(sb.toString());
    }

    private void displayAlloyResults(Map<String, Double> additions, double weight) {
        StringBuilder sb = new StringBuilder();
        sb.append("РАСЧЕТ ЛЕГИРУЮЩИХ ДОБАВОК:\n");
        sb.append("══════════════════════════════════════════════════════\n\n");
        sb.append(String.format("Масса стали: %.1f т\n\n", weight));

        sb.append("Необходимое количество ферросплавов:\n");
        sb.append("──────────────────────────────────────────────────────\n");

        // Примерные стоимости ферросплавов
        Map<String, String> alloyMaterials = new HashMap<>();
        alloyMaterials.put("C", "Ферроуглерод (75% C)");
        alloyMaterials.put("Mn", "Ферромарганец (78% Mn)");
        alloyMaterials.put("Si", "Ферросилиций (75% Si)");
        alloyMaterials.put("Cr", "Феррохром (60% Cr)");

        Map<String, Double> materialPrices = new HashMap<>();
        materialPrices.put("C", 50.0);    // руб/кг
        materialPrices.put("Mn", 80.0);
        materialPrices.put("Si", 70.0);
        materialPrices.put("Cr", 120.0);

        double totalCost = 0;

        for (Map.Entry<String, Double> entry : additions.entrySet()) {
            String element = entry.getKey();
            double amount = entry.getValue();
            double price = materialPrices.getOrDefault(element, 100.0);
            double cost = amount * price;
            totalCost += cost;

            sb.append(String.format("  %s: %6.1f кг  (%s)\n",
                    element, amount, alloyMaterials.get(element)));
            sb.append(String.format("       Стоимость: %6.0f руб\n", cost));
        }

        sb.append("\n──────────────────────────────────────────────────────\n");
        sb.append(String.format("  Общая стоимость легирования: %8.0f руб\n", totalCost));
        sb.append("══════════════════════════════════════════════════════\n");

        alloyResultArea.setText(sb.toString());
    }

    private void saveToDatabase() {
        try {
            double weight = Double.parseDouble(weightField.getText());
            double initOxygen = Double.parseDouble(initialOxygenField.getText());
            double targetOxygen = Double.parseDouble(targetOxygenField.getText());
            String deoxidizer = (String) deoxidizerCombo.getSelectedItem();
            String deoxidizerCode = getDeoxidizerCode(deoxidizer);
            double efficiency = Double.parseDouble(efficiencyField.getText());

            // Расчет для получения значений
            DeoxidationCalculator.CalculationResult result =
                    calculator.calculate(weight, initOxygen, targetOxygen,
                            deoxidizerCode, efficiency);

            String sql = "INSERT INTO deoxidation_calculations " +
                    "(calculation_date, steel_weight, initial_oxygen, target_oxygen, " +
                    "deoxidizer_type, efficiency, oxygen_to_remove, deoxidizer_amount, " +
                    "temperature_change, cost, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                pstmt.setDouble(2, weight);
                pstmt.setDouble(3, initOxygen);
                pstmt.setDouble(4, targetOxygen);
                pstmt.setString(5, deoxidizer);
                pstmt.setDouble(6, efficiency);
                pstmt.setDouble(7, result.getOxygenToRemove());
                pstmt.setDouble(8, result.getDeoxidizerAmount());
                pstmt.setDouble(9, result.getTemperatureChange());
                pstmt.setDouble(10, result.getCost());
                pstmt.setString(11, "Расчет через графический интерфейс");

                pstmt.executeUpdate();

                JOptionPane.showMessageDialog(this,
                        "Результаты успешно сохранены в базу данных!",
                        "Сохранение",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка сохранения в БД: " + e.getMessage(),
                        "Ошибка БД",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Сначала выполните расчет!",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadFromDatabase() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(
                     "SELECT * FROM deoxidation_calculations ORDER BY id DESC LIMIT 1")) {

            if (rs.next()) {
                weightField.setText(String.valueOf(rs.getDouble("steel_weight")));
                initialOxygenField.setText(String.valueOf(rs.getDouble("initial_oxygen")));
                targetOxygenField.setText(String.valueOf(rs.getDouble("target_oxygen")));

                String deoxidizer = rs.getString("deoxidizer_type");
                for (int i = 0; i < deoxidizerCombo.getItemCount(); i++) {
                    if (deoxidizerCombo.getItemAt(i).equals(deoxidizer)) {
                        deoxidizerCombo.setSelectedIndex(i);
                        break;
                    }
                }

                efficiencyField.setText(String.valueOf(rs.getDouble("efficiency")));

                // Пересчет и отображение
                calculateDeoxidation();

                JOptionPane.showMessageDialog(this,
                        "Данные загружены из последнего расчета в БД",
                        "Загрузка",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "В базе данных нет сохраненных расчетов",
                        "Информация",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Ошибка загрузки из БД: " + e.getMessage(),
                    "Ошибка БД",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadLastCalculation() {
        // Попытка загрузить последний расчет при открытии окна
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                loadFromDatabase();
            }
        });
    }

    private void clearAll() {
        weightField.setText("150.0");
        initialOxygenField.setText("0.045");
        targetOxygenField.setText("0.003");
        efficiencyField.setText("85");
        carbonField.setText("0.18");
        manganeseField.setText("1.20");
        siliconField.setText("0.35");
        chromiumField.setText("0.30");
        resultArea.setText("");
        alloyResultArea.setText("");

        JOptionPane.showMessageDialog(this,
                "Все поля очищены. Установлены значения по умолчанию.",
                "Очистка",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String getDeoxidizerCode(String deoxidizer) {
        if (deoxidizer.contains("Al")) return "Al";
        if (deoxidizer.contains("Si")) return "Si";
        if (deoxidizer.contains("Mn")) return "Mn";
        if (deoxidizer.contains("Ca")) return "Ca";
        return "Al";
    }
}