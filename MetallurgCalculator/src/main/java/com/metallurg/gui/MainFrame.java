package com.metallurg.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {

    public MainFrame() {
        setupWindow();
        setupMenu();
        setupContent();
    }

    private void setupWindow() {
        setTitle("Калькулятор металлурга - Вариант 4");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();

        // Меню Файл
        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        fileMenu.add(exitItem);

        // Меню Расчеты
        JMenu calcMenu = new JMenu("Расчеты");
        JMenuItem deoxItem = new JMenuItem("Раскисление стали");
        JMenuItem ccmItem = new JMenuItem("Параметры МНЛЗ");

        deoxItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openDeoxidationFrame();
            }
        });

        ccmItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCCMFrame();
            }
        });

        calcMenu.add(deoxItem);
        calcMenu.add(ccmItem);

        // Меню Справка
        JMenu helpMenu = new JMenu("Справка");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAboutDialog();
            }
        });
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(calcMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

    private void setupContent() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Заголовок
        JLabel title = new JLabel("КАЛЬКУЛЯТОР МЕТАЛЛУРГА", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(new Color(0, 100, 200));
        mainPanel.add(title, BorderLayout.NORTH);

        // Подзаголовок
        JLabel subtitle = new JLabel("Вариант 4: Расчет раскисления стали и параметров МНЛЗ",
                JLabel.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        mainPanel.add(subtitle, BorderLayout.CENTER);

        // Панель с кнопками
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JButton btn1 = createButton("Раскисление стали", Color.GREEN,
                "Расчет количества раскислителей и легирующих добавок");
        JButton btn2 = createButton("Параметры МНЛЗ", Color.BLUE,
                "Расчет скорости литья, расхода воды и тепловых потоков");
        JButton btn3 = createButton("База данных", Color.MAGENTA,
                "Управление данными плавок и расчетов");
        JButton btn4 = createButton("Отчеты", Color.ORANGE,
                "Генерация PDF отчетов и графиков");

        btn1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openDeoxidationFrame();
            }
        });

        btn2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openCCMFrame();
            }
        });

        buttonPanel.add(btn1);
        buttonPanel.add(btn2);
        buttonPanel.add(btn3);
        buttonPanel.add(btn4);

        mainPanel.add(buttonPanel, BorderLayout.CENTER);

        // Статус бар
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());

        JLabel status = new JLabel(" Готов к работе ");
        JLabel version = new JLabel(" Версия 1.0 ");

        statusPanel.add(status, BorderLayout.WEST);
        statusPanel.add(version, BorderLayout.EAST);

        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JButton createButton(String text, Color color, String tooltip) {
        JButton button = new JButton("<html><center><b>" + text + "</b></center></html>");
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 16));
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void openDeoxidationFrame() {
        DeoxidationFrame frame = new DeoxidationFrame();
        frame.setVisible(true);
    }

    private void openCCMFrame() {
        JOptionPane.showMessageDialog(this,
                "Модуль расчета параметров МНЛЗ\n\n" +
                        "В разработке...",
                "Информация",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Калькулятор металлурга v1.0\n\n" +
                        "Вариант 4 курсового проекта\n\n" +
                        "Задачи:\n" +
                        "1. Расчет раскисления и легирования стали\n" +
                        "2. Расчет параметров МНЛЗ\n\n" +
                        "Разработано на Java Swing\n" +
                        "База данных: SQLite\n\n" +
                        "© 2024",
                "О программе",
                JOptionPane.INFORMATION_MESSAGE);
    }
}