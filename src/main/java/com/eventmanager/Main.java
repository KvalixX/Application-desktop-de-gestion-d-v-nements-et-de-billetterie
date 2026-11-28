package com.eventmanager;

import com.eventmanager.ui.LoginFrame;

import javax.swing.*;

/**
 * Point d'entrée de l'application EventManager.
 */
public class Main {
    public static void main(String[] args) {
        // Active l'antialiasing du texte pour un rendu moderne
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
