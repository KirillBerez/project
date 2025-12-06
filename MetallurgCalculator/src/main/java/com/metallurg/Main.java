package com.metallurg;

import com.metallurg.gui.MainFrame;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Устанавливаем системный Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Ошибка установки внешнего вида: " + e.getMessage());
        }

        // Запускаем GUI в потоке событий Swing
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            }
        });
    }
}